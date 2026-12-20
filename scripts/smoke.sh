#!/usr/bin/env bash
# End-to-end smoke test of the running beta through the web's nginx: register, create, search, join, recommend.
set -euo pipefail
BASE="${1:-http://localhost:3000}"
RUN="$(date +%s)"

fail() { echo "SMOKE FAILED: $*" >&2; exit 1; }

for _ in $(seq 1 90); do
  curl -fsS "$BASE/api/health" >/dev/null 2>&1 && break
  sleep 2
done
curl -fsS "$BASE/api/health" >/dev/null || fail "the API does not answer at $BASE/api/health"
curl -fsS "$BASE/" | grep -q '<div id="root">' || fail "the web is not served at $BASE/"
# REQ-WEB-001: the web links its icons and serves each one with its own type.
HOME_PAGE=$(curl -fsS "$BASE/")
for rel in 'rel="icon"' 'rel="apple-touch-icon"'; do
  grep -q "$rel" <<<"$HOME_PAGE" || fail "index.html does not link $rel"
done
for icon in favicon.svg:image/svg+xml favicon-32.png:image/png apple-touch-icon.png:image/png; do
  TYPE=$(curl -fsS -o /dev/null -w '%{content_type}' "$BASE/${icon%%:*}") || fail "the icon /${icon%%:*} is not served"
  [[ "$TYPE" == "${icon#*:}"* ]] || fail "/${icon%%:*} is served as '$TYPE', not ${icon#*:}"
done

# REQ-API-008: the security headers reach the browser, also through nginx.
HEADERS=$(curl -fsS -D - -o /dev/null "$BASE/")
for header in content-security-policy referrer-policy permissions-policy x-content-type-options x-frame-options; do
  grep -qi "^$header:" <<<"$HEADERS" || fail "the web is served without the $header header"
done
grep -qi "^content-security-policy:.*connect-src 'self' https://us.i.posthog.com;" <<<"$HEADERS" \
  || fail "the content security policy does not let the web reach PostHog (REQ-WEB-009)"

# REQ-WEB-003, REQ-WEB-004 and REQ-WEB-006: search engines get robots.txt and the sitemap, assets are cached and compressed.
curl -fsS "$BASE/robots.txt" | grep -q '^Sitemap: http' || fail "robots.txt does not link the sitemap"
curl -fsS "$BASE/sitemap.xml" | grep -q '<urlset' || fail "the sitemap is not served"
ASSET=$(curl -fsS "$BASE/" | grep -o '/assets/[^"]*\.js' | head -1)
ASSET_HEADERS=$(curl -fsS -D - -o /dev/null -H 'Accept-Encoding: gzip' "$BASE$ASSET")
grep -qi '^cache-control:.*max-age=31536000' <<<"$ASSET_HEADERS" || fail "$ASSET is not cached for a year"
grep -qi '^content-encoding: gzip' <<<"$ASSET_HEADERS" || fail "$ASSET is not compressed"

register() {
  curl -fsS -X POST "$BASE/api/auth/register" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$1$RUN\",\"email\":\"$1$RUN@example.com\",\"password\":\"smoke-password\"}" | jq -r .token
}

OWNER=$(register owner)
DRUMMER=$(register drummer)
[ -n "$OWNER" ] && [ "$OWNER" != null ] || fail "register did not return a token"

curl -fsS -X PUT "$BASE/api/users/me/profile" -H "Authorization: Bearer $DRUMMER" -H 'Content-Type: application/json' \
  -d '{"city":"Madrid","instruments":[{"instrument":"DRUMS","level":"ADVANCED"}],"genres":["FUNK"]}' >/dev/null

SPACE=$(curl -fsS -X POST "$BASE/api/spaces" -H "Authorization: Bearer $OWNER" -H 'Content-Type: application/json' \
  -d "{\"name\":\"Smoke band $RUN\",\"description\":\"Smoke test\",\"type\":\"BAND\",\"city\":\"Smoke$RUN\",\"genres\":[\"FUNK\"],\"openPositions\":[{\"instrument\":\"DRUMS\",\"minLevel\":\"INTERMEDIATE\"}]}" | jq -r .id)

FOUND=$(curl -fsS "$BASE/api/spaces?city=Smoke$RUN&instrument=DRUMS" | jq -r '.items[0].id')
[ "$FOUND" = "$SPACE" ] || fail "search did not find space $SPACE"

curl -fsS "$BASE/api/spaces/recommended" -H "Authorization: Bearer $DRUMMER" | jq -e "map(.id) | index($SPACE)" >/dev/null \
  || fail "space $SPACE is not recommended to the drummer"

curl -fsS -X POST "$BASE/api/spaces/$SPACE/join" -H "Authorization: Bearer $DRUMMER" | jq -e '.members | length == 2' >/dev/null \
  || fail "joining did not add the drummer"

curl -fsS "$BASE/api/spaces/trending?hours=1" | jq -e "map(.id) | index($SPACE)" >/dev/null || fail "space $SPACE is not trending"

curl -fsS "$BASE/spaces/$SPACE" | grep -q '<div id="root">' || fail "the web does not serve its routes"
curl -fsS "$BASE/spaces/$SPACE" | grep -q "og:title\" content=\"Smoke band $RUN · Symphony\"" \
  || fail "the page of space $SPACE does not carry its own link preview"

echo "Smoke test passed: space $SPACE"

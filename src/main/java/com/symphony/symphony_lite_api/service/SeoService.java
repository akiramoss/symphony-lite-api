package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.model.Space;
import com.symphony.symphony_lite_api.projection.SitemapEntry;
import com.symphony.symphony_lite_api.repository.SpaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What search engines and link previews read: robots.txt, the sitemap and the web page of a space. */
@Service
@RequiredArgsConstructor
public class SeoService {

    private static final String INDEX = "classpath:/static/index.html";
    private static final int MAX_DESCRIPTION = 200;
    private static final List<String> PRIVATE_PATHS = List.of("/api/", "/perfil", "/nuevo", "/para-ti", "/musicos/");

    private final SpaceRepository spaceRepository;
    private final ResourceLoader resourceLoader;

    public String robots(String baseUrl) {
        StringBuilder robots = new StringBuilder("User-agent: *\nAllow: /\n");
        PRIVATE_PATHS.forEach(path -> robots.append("Disallow: ").append(path).append('\n'));
        return robots.append("\nSitemap: ").append(baseUrl).append("/sitemap.xml\n").toString();
    }

    public String sitemap(String baseUrl) {
        StringBuilder xml = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                """);
        xml.append("  <url><loc>").append(baseUrl).append("/</loc></url>\n");
        for (SitemapEntry space : spaceRepository.findSitemapEntries()) {
            xml.append("  <url><loc>").append(baseUrl).append("/spaces/").append(space.getId()).append("</loc>")
                    .append("<lastmod>").append(space.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate())
                    .append("</lastmod></url>\n");
        }
        return xml.append("</urlset>\n").toString();
    }

    /** The web's index.html, with the title and the link-preview metadata of the space when it exists. */
    @Transactional(readOnly = true)
    public String spacePage(long spaceId, String baseUrl) {
        String html = index();
        return spaceRepository.findById(spaceId)
                .map(space -> withMetadata(html, space, baseUrl + "/spaces/" + spaceId))
                .orElse(html);
    }

    private static String withMetadata(String html, Space space, String url) {
        String title = HtmlUtils.htmlEscape(space.getName() + " · Symphony", StandardCharsets.UTF_8.name());
        String description = HtmlUtils.htmlEscape(shorten(space.getDescription()), StandardCharsets.UTF_8.name());
        String page = replace(html, "<title>[^<]*</title>", "<title>" + title + "</title>");
        page = replaceMeta(page, "name", "description", description);
        page = replaceMeta(page, "property", "og:title", title);
        page = replaceMeta(page, "property", "og:description", description);
        return replaceMeta(page, "property", "og:url", HtmlUtils.htmlEscape(url, StandardCharsets.UTF_8.name()));
    }

    private static String replaceMeta(String html, String attribute, String key, String content) {
        return replace(html, "<meta " + attribute + "=\"" + Pattern.quote(key) + "\" content=\"[^\"]*\"",
                "<meta " + attribute + "=\"" + key + "\" content=\"" + content + "\"");
    }

    private static String replace(String html, String regex, String replacement) {
        return Pattern.compile(regex).matcher(html).replaceFirst(Matcher.quoteReplacement(replacement));
    }

    private static String shorten(String text) {
        String flat = text.replaceAll("\\s+", " ").strip();
        if (flat.codePointCount(0, flat.length()) <= MAX_DESCRIPTION) {
            return flat;
        }
        // Cut by code points, not chars, so an emoji is never split in half.
        return flat.substring(0, flat.offsetByCodePoints(0, MAX_DESCRIPTION - 1)).stripTrailing() + "…";
    }

    private String index() {
        try (InputStream in = resourceLoader.getResource(INDEX).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("The web is not packaged with the API", e);
        }
    }
}

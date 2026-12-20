package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SeoTests extends ApiTest {

    @Test
    @DisplayName("REQ-WEB-003 robots.txt oculta las páginas con sesión y enlaza el sitemap con el dominio de la petición")
    void robotsHidesPrivatePagesAndLinksTheSitemap() throws Exception {
        String robots = mvc.perform(get("/robots.txt")
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Host", "symphony.example"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andReturn().getResponse().getContentAsString();

        assertThat(robots).contains("User-agent: *", "Allow: /", "Disallow: /api/", "Disallow: /perfil",
                "Disallow: /nuevo", "Disallow: /para-ti", "Disallow: /musicos/");
        assertThat(robots.strip()).endsWith("Sitemap: https://symphony.example/sitemap.xml");
    }

    @Test
    @DisplayName("REQ-WEB-004 el sitemap lista la portada y cada space con su día de creación")
    void sitemapListsHomeAndSpaces() throws Exception {
        long spaceId = createSpace();

        String sitemap = mvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andReturn().getResponse().getContentAsString();

        assertThat(sitemap).startsWith("<?xml")
                .contains("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">")
                .contains("<loc>http://localhost/</loc>")
                .contains("<loc>http://localhost/spaces/" + spaceId + "</loc>")
                .containsPattern("<lastmod>\\d{4}-\\d{2}-\\d{2}</lastmod>");
    }

    @Test
    @DisplayName("REQ-WEB-005 la ficha de un space se sirve con su nombre y su descripción escapados en los metadatos")
    void spacePageCarriesItsOwnMetadata() throws Exception {
        Session owner = register();
        String body = "{\"name\":\"Los <Riffs> & \\\"Co\\\"\",\"description\":\"Ensayamos los martes en Lavapiés\",\"type\":\"BAND\"}";
        long spaceId = createSpace(owner, body);

        String html = mvc.perform(get("/spaces/{id}", spaceId).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("<title>Los &lt;Riffs&gt; &amp; &quot;Co&quot; · Symphony</title>")
                .contains("<meta property=\"og:title\" content=\"Los &lt;Riffs&gt; &amp; &quot;Co&quot; · Symphony\" />")
                .contains("<meta property=\"og:description\" content=\"Ensayamos los martes en Lavapiés\" />")
                .contains("<meta name=\"description\" content=\"Ensayamos los martes en Lavapiés\" />")
                .contains("<meta property=\"og:url\" content=\"http://localhost/spaces/" + spaceId + "\" />")
                .contains("symphony-test-web")
                .doesNotContain("<Riffs>");
    }

    @Test
    @DisplayName("REQ-WEB-005 una descripción larga se recorta a 200 caracteres sin partir un emoji, con los especiales escapados")
    void longDescriptionIsShortened() throws Exception {
        Session owner = register();
        String description = "<b>\\\"Rock\\\" & roll</b> " + "x".repeat(176) + "🎸🎸🎸 más texto que sobra";
        String body = "{\"name\":\"Larga\",\"description\":\"" + description + "\",\"type\":\"BAND\"}";
        long spaceId = createSpace(owner, body);

        String html = mvc.perform(get("/spaces/{id}", spaceId).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String shortened = "<b>\"Rock\" & roll</b> " + "x".repeat(176) + "🎸🎸";
        String expected = org.springframework.web.util.HtmlUtils.htmlEscape(shortened, "UTF-8") + "…";
        assertThat(html).contains("<meta property=\"og:description\" content=\"" + expected + "\" />")
                .doesNotContain("<b>");
        assertThat(shortened.codePointCount(0, shortened.length())).isEqualTo(199);
    }

    @Test
    @DisplayName("REQ-WEB-005 la ficha de un space que no existe se sirve con la página de siempre")
    void missingSpacePageIsThePlainWeb() throws Exception {
        mvc.perform(get("/spaces/{id}", 999_999_999L).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Symphony</title>")))
                .andExpect(content().string(containsString("symphony-test-web")));
    }

    @Test
    @DisplayName("REQ-WEB-006 los ficheros de /assets se guardan un año en caché e index.html no")
    void assetsAreCachedAndIndexIsNot() throws Exception {
        mvc.perform(get("/assets/app.js"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("max-age=31536000")))
                .andExpect(header().string("Cache-Control", containsString("public")));
        mvc.perform(get("/index.html"))
                .andExpect(header().string("Cache-Control", not(containsString("max-age=31536000"))))
                .andExpect(header().string("Cache-Control", containsString("no-cache")));
    }
}

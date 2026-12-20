package com.symphony.symphony_lite_api.controller;

import com.symphony.symphony_lite_api.service.SeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Pages outside /api for search engines and link previews (REQ-WEB-003 to REQ-WEB-005). */
@RestController
@RequiredArgsConstructor
public class SeoController {

    private final SeoService seoService;

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots() {
        return seoService.robots(baseUrl());
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        return seoService.sitemap(baseUrl());
    }

    @GetMapping(value = "/spaces/{id:\\d+}", produces = MediaType.TEXT_HTML_VALUE)
    public String spacePage(@PathVariable long id) {
        return seoService.spacePage(id, baseUrl());
    }

    // Scheme and host of the request, behind Render's proxy too (server.forward-headers-strategy).
    private static String baseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }
}

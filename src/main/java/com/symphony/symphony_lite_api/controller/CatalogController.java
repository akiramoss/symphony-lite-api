package com.symphony.symphony_lite_api.controller;

import com.symphony.symphony_lite_api.dto.CatalogResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {

    @GetMapping("/api/catalog")
    public CatalogResponse getCatalog() {
        return CatalogResponse.all();
    }
}

package com.example.playground.controller;

import com.example.playground.api.PageResponse;
import com.example.playground.api.Requests.ProductRequest;
import com.example.playground.api.Requests.StockAdjustment;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping
    public PageResponse<Product> list(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size,
                                      @RequestParam(defaultValue = "name") String sort) {
        return catalog.list(keyword, category, page, size, sort);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable long id) { return catalog.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request) { return catalog.create(request); }

    @PutMapping("/{id}")
    public Product update(@PathVariable long id, @Valid @RequestBody ProductRequest request) {
        return catalog.update(id, request);
    }

    @PatchMapping("/{id}/stock")
    public Product adjustStock(@PathVariable long id, @Valid @RequestBody StockAdjustment adjustment) {
        return catalog.adjustStock(id, adjustment.delta());
    }
}

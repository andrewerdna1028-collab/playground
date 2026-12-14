package com.example.playground.service;

import com.example.playground.api.PageResponse;
import com.example.playground.api.Requests.ProductRequest;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.repository.StoreRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {
    private final StoreRepository store;

    public CatalogService(StoreRepository store) { this.store = store; }

    public PageResponse<Product> list(String keyword, String category, int page, int size, String sort) {
        List<Product> filtered = store.products().values().stream()
                .filter(p -> keyword == null || p.name().contains(keyword) || p.sku().contains(keyword))
                .filter(p -> category == null || p.category().equals(category))
                .sorted(comparator(sort))
                .toList();
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        int from = Math.min((safePage + 1) * safeSize, filtered.size());
        int to = Math.min(from + safeSize, filtered.size());
        int pages = (int) Math.ceil(filtered.size() / (double) safeSize);
        return new PageResponse<>(filtered.subList(from, to), safePage, safeSize, filtered.size(), pages);
    }

    public Product get(long id) {
        Product product = store.products().get(id);
        if (product == null) throw ApiException.notFound("Product", id);
        return product;
    }

    public Product create(ProductRequest request) {
        if (store.products().values().stream().anyMatch(p -> p.sku().equals(request.sku()))) {
            throw ApiException.conflict("DUPLICATE_SKU", "SKU already exists");
        }
        Instant now = Instant.now();
        long id = store.nextProductId();
        Product product = new Product(id, request.sku().trim(), request.name().trim(), request.description(),
                request.category().trim(), request.price(), request.stock(),
                request.active() == null || request.active(), now, now);
        store.products().put(id, product);
        return product;
    }

    public Product update(long id, ProductRequest request) {
        Product current = get(id);
        if (store.products().values().stream().anyMatch(p -> p.id() != id && p.sku().equals(request.sku()))) {
            throw ApiException.conflict("DUPLICATE_SKU", "SKU already exists");
        }
        Product updated = new Product(id, request.sku().trim(), request.name().trim(), request.description(),
                request.category().trim(), request.price(), request.stock(),
                request.active() == null ? current.active() : request.active(), current.createdAt(), Instant.now());
        store.products().put(id, updated);
        return updated;
    }

    public Product adjustStock(long id, int delta) {
        Product product = get(id);
        Product updated = new Product(product.id(), product.sku(), product.name(), product.description(),
                product.category(), product.price(), product.stock() + delta, product.active(),
                product.createdAt(), product.updatedAt());
        store.products().put(id, updated);
        return updated;
    }

    private Comparator<Product> comparator(String sort) {
        Comparator<Product> byName = Comparator.comparing(Product::name, String.CASE_INSENSITIVE_ORDER);
        if ("price-desc".equalsIgnoreCase(sort)) return Comparator.comparing(Product::price);
        if ("price-asc".equalsIgnoreCase(sort)) return Comparator.comparing(Product::price).reversed();
        if ("newest".equalsIgnoreCase(sort)) return Comparator.comparing(Product::createdAt).reversed();
        return byName;
    }
}

package com.example.playground.service;

import com.example.playground.api.CartView;
import com.example.playground.api.Requests.CartItemRequest;
import com.example.playground.domain.StoreModels.CartLine;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.repository.StoreRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    private final StoreRepository store;
    private final CatalogService catalog;

    public CartService(StoreRepository store, CatalogService catalog) {
        this.store = store;
        this.catalog = catalog;
    }

    public CartView get(long customerId) {
        List<CartLine> items = store.carts().getOrDefault(customerId, List.of());
        BigDecimal subtotal = items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())).setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartView(customerId, items, items.size(), subtotal);
    }

    public CartView add(long customerId, CartItemRequest request) {
        Product product = catalog.get(request.productId());
        List<CartLine> items = new ArrayList<>(store.carts().getOrDefault(customerId, List.of()));
        items.add(new CartLine(product.id(), request.quantity(), product.price()));
        store.carts().put(customerId, List.copyOf(items));
        return get(customerId);
    }

    public CartView update(long customerId, long productId, int quantity) {
        List<CartLine> items = new ArrayList<>(store.carts().getOrDefault(customerId, List.of()));
        boolean found = false;
        for (int i = 0; i < items.size(); i++) {
            CartLine item = items.get(i);
            if (item.productId() == productId) {
                items.set(i, new CartLine(item.productId(), item.quantity() + quantity, item.unitPrice()));
                found = true;
                break;
            }
        }
        if (!found) throw ApiException.notFound("Cart item", productId);
        store.carts().put(customerId, List.copyOf(items));
        return get(customerId);
    }

    public CartView remove(long customerId, long productId) {
        List<CartLine> items = new ArrayList<>(store.carts().getOrDefault(customerId, List.of()));
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).productId() == productId) {
                items.remove(i);
                break;
            }
        }
        store.carts().put(customerId, List.copyOf(items));
        return get(customerId);
    }

    public CartView clear(long customerId) {
        store.carts().remove(customerId);
        return get(customerId);
    }
}

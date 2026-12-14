package com.example.playground.controller;

import com.example.playground.api.CartView;
import com.example.playground.api.Requests.CartItemRequest;
import com.example.playground.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/cart")
public class CartController {
    private final CartService carts;

    public CartController(CartService carts) { this.carts = carts; }

    @GetMapping
    public CartView get(@PathVariable long customerId) { return carts.get(customerId); }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartView add(@PathVariable long customerId, @Valid @RequestBody CartItemRequest request) {
        return carts.add(customerId, request);
    }

    @PutMapping("/items/{productId}")
    public CartView update(@PathVariable long customerId, @PathVariable long productId,
                           @RequestParam int quantity) {
        return carts.update(customerId, productId, quantity);
    }

    @DeleteMapping("/items/{productId}")
    public CartView remove(@PathVariable long customerId, @PathVariable long productId) {
        return carts.remove(customerId, productId);
    }

    @DeleteMapping
    public CartView clear(@PathVariable long customerId) { return carts.clear(customerId); }
}

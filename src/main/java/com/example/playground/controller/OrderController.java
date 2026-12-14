package com.example.playground.controller;

import com.example.playground.api.Requests.CheckoutRequest;
import com.example.playground.api.Requests.ReturnRequest;
import com.example.playground.domain.StoreModels.Order;
import com.example.playground.service.CheckoutService;
import com.example.playground.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final CheckoutService checkout;
    private final OrderService orders;

    public OrderController(CheckoutService checkout, OrderService orders) {
        this.checkout = checkout;
        this.orders = orders;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(@Valid @RequestBody CheckoutRequest request) { return checkout.checkout(request); }

    @GetMapping("/orders/{id}")
    public Order get(@PathVariable long id) { return orders.get(id); }

    @GetMapping("/customers/{customerId}/orders")
    public List<Order> byCustomer(@PathVariable long customerId) { return orders.byCustomer(customerId); }

    @PostMapping("/orders/{id}/cancel")
    public Order cancel(@PathVariable long id) { return orders.cancel(id); }

    @PatchMapping("/orders/{id}/status")
    public Order setStatus(@PathVariable long id, @RequestParam String status) {
        return orders.setStatus(id, status);
    }

    @PostMapping("/orders/{id}/returns")
    @ResponseStatus(HttpStatus.CREATED)
    public Order requestReturn(@PathVariable long id, @RequestBody(required = false) ReturnRequest request) {
        return orders.requestReturn(id, request == null ? null : request.reason());
    }
}

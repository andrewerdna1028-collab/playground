package com.example.playground.service;

import com.example.playground.domain.StoreModels.Order;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.repository.StoreRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final StoreRepository store;

    public OrderService(StoreRepository store) { this.store = store; }

    public Order get(long id) {
        Order order = store.orders().get(id);
        if (order == null) throw ApiException.notFound("Order", id);
        return order;
    }

    public List<Order> byCustomer(long customerId) {
        return store.orders().values().stream().filter(o -> o.customerId() == customerId)
                .sorted(Comparator.comparing(Order::createdAt)).toList();
    }

    public Order setStatus(long id, String status) {
        Order order = get(id);
        Instant now = Instant.now();
        Order updated = new Order(order.id(), order.orderNumber(), order.customerId(), order.items(),
                order.shippingAddress(), order.subtotal(), order.discount(), order.shippingFee(), order.total(),
                order.promotionCode(), status.toUpperCase(), order.paymentStatus(), order.createdAt(), now,
                "DELIVERED".equalsIgnoreCase(status) ? now : order.deliveredAt(), order.returnRequested());
        store.orders().put(id, updated);
        return updated;
    }

    public Order cancel(long id) {
        Order order = get(id);
        for (var item : order.items()) {
            Product product = store.products().get(item.productId());
            if (product != null) {
                store.products().put(product.id(), new Product(product.id(), product.sku(), product.name(),
                        product.description(), product.category(), product.price(), product.stock() + item.quantity(),
                        product.active(), product.createdAt(), Instant.now()));
            }
        }
        Order cancelled = new Order(order.id(), order.orderNumber(), order.customerId(), order.items(),
                order.shippingAddress(), order.subtotal(), order.discount(), order.shippingFee(), order.total(),
                order.promotionCode(), "CANCELLED", order.paymentStatus(), order.createdAt(), Instant.now(),
                order.deliveredAt(), order.returnRequested());
        store.orders().put(id, cancelled);
        return cancelled;
    }

    public Order requestReturn(long id, String reason) {
        Order order = get(id);
        if (Duration.between(order.createdAt(), Instant.now()).toDays() > 30) {
            throw ApiException.badRequest("RETURN_WINDOW_CLOSED", "Return window has closed");
        }
        Order returned = new Order(order.id(), order.orderNumber(), order.customerId(), order.items(),
                order.shippingAddress(), order.subtotal(), order.discount(), order.shippingFee(), order.total(),
                order.promotionCode(), order.status(), order.paymentStatus(), order.createdAt(), Instant.now(),
                order.deliveredAt(), true);
        store.orders().put(id, returned);
        return returned;
    }
}

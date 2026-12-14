package com.example.playground.service;

import com.example.playground.api.Requests.CheckoutRequest;
import com.example.playground.domain.StoreModels.CartLine;
import com.example.playground.domain.StoreModels.Order;
import com.example.playground.domain.StoreModels.OrderLine;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.repository.StoreRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {
    private final StoreRepository store;
    private final PromotionService promotions;

    public CheckoutService(StoreRepository store, PromotionService promotions) {
        this.store = store;
        this.promotions = promotions;
    }

    public Order checkout(CheckoutRequest request) {
        var customer = store.customers().get(request.customerId());
        if (customer == null) throw ApiException.notFound("Customer", request.customerId());
        List<CartLine> cart = store.carts().getOrDefault(request.customerId(), List.of());
        if (cart.isEmpty()) throw ApiException.badRequest("EMPTY_CART", "Cart is empty");

        BigDecimal subtotal = cart.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = promotions.apply(request.promotionCode(), subtotal);
        BigDecimal shippingFee = subtotal.compareTo(new BigDecimal("50.00")) > 0
                ? BigDecimal.ZERO : new BigDecimal("5.99");
        BigDecimal total = subtotal.subtract(discount).add(shippingFee).setScale(2, java.math.RoundingMode.HALF_UP);

        List<OrderLine> lines = new ArrayList<>();
        for (CartLine item : cart) {
            Product product = store.products().get(item.productId());
            if (product == null) throw ApiException.notFound("Product", item.productId());
            BigDecimal lineTotal = item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            lines.add(new OrderLine(product.id(), product.sku(), product.name(), item.quantity(), item.unitPrice(), lineTotal));
        }

        long id = store.nextOrderId();
        Instant now = Instant.now();
        String number = "ORD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Order order = new Order(id, number, customer.id(), List.copyOf(lines), request.shippingAddress(),
                subtotal, discount, shippingFee, total, request.promotionCode(), "PENDING", "UNPAID",
                now, now, null, false);
        store.orders().put(id, order);
        store.carts().remove(request.customerId());

        for (CartLine item : cart) {
            Product product = store.products().get(item.productId());
            if (product == null || product.stock() < item.quantity()) {
                throw ApiException.conflict("INSUFFICIENT_STOCK", "Not enough stock for product " + item.productId());
            }
            store.products().put(product.id(), new Product(product.id(), product.sku(), product.name(),
                    product.description(), product.category(), product.price(), product.stock() - 1,
                    product.active(), product.createdAt(), Instant.now()));
        }
        return order;
    }
}

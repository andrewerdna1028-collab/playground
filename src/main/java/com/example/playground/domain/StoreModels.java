package com.example.playground.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class StoreModels {
    private StoreModels() {}

    public record Product(long id, String sku, String name, String description,
                          String category, BigDecimal price, int stock,
                          boolean active, Instant createdAt, Instant updatedAt) {}

    public record Customer(long id, String name, String email, String phone,
                           boolean active, Instant createdAt, Instant updatedAt) {}

    public record CartLine(long productId, int quantity, BigDecimal unitPrice) {}

    public record OrderLine(long productId, String sku, String productName,
                            int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}

    public record Order(long id, String orderNumber, long customerId,
                        List<OrderLine> items, String shippingAddress,
                        BigDecimal subtotal, BigDecimal discount, BigDecimal shippingFee,
                        BigDecimal total, String promotionCode, String status,
                        String paymentStatus, Instant createdAt, Instant updatedAt,
                        Instant deliveredAt, boolean returnRequested) {}

    public record Promotion(String code, String type, BigDecimal value,
                            BigDecimal minimumSpend, BigDecimal maximumDiscount,
                            int usageLimit, int usedCount, boolean active,
                            Instant startsAt, Instant endsAt) {}
}

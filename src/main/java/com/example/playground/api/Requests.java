package com.example.playground.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public final class Requests {
    private Requests() {}

    public record ProductRequest(@NotBlank String sku, @NotBlank String name,
                                 String description, @NotBlank String category,
                                 @NotNull @Min(0) BigDecimal price,
                                 @Min(0) int stock, Boolean active) {}

    public record StockAdjustment(@NotNull Integer delta) {}

    public record CustomerRequest(@NotBlank String name, @NotBlank @Email String email,
                                  String phone, Boolean active) {}

    public record CartItemRequest(@NotNull Long productId, @NotNull @Positive Integer quantity) {}

    public record CheckoutRequest(@NotNull Long customerId, String promotionCode,
                                  @NotBlank String shippingAddress) {}

    public record ReturnRequest(String reason) {}
}

package com.example.playground.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SalesReport(LocalDate from, LocalDate to, long orderCount,
                          BigDecimal revenue, BigDecimal averageOrderValue,
                          List<ProductSales> topProducts) {
    public record ProductSales(long productId, String name, int unitsSold, BigDecimal revenue) {}
}

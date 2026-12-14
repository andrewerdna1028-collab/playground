package com.example.playground.service;

import com.example.playground.api.SalesReport;
import com.example.playground.api.SalesReport.ProductSales;
import com.example.playground.domain.StoreModels.Order;
import com.example.playground.domain.StoreModels.OrderLine;
import com.example.playground.repository.StoreRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ReportingService {
    private final StoreRepository store;

    public ReportingService(StoreRepository store) { this.store = store; }

    public SalesReport sales(LocalDate from, LocalDate to) {
        var start = from.atStartOfDay(ZoneId.systemDefault()).toInstant();
        var end = to.atStartOfDay(ZoneId.systemDefault()).toInstant();
        List<Order> orders = store.orders().values().stream()
                .filter(o -> !o.createdAt().isBefore(start) && o.createdAt().isBefore(end))
                .toList();
        BigDecimal revenue = orders.stream().map(Order::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        long customerCount = store.customers().size();
        BigDecimal average = customerCount == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(customerCount), 2, RoundingMode.HALF_UP);

        Map<Long, ProductSales> products = new HashMap<>();
        for (Order order : store.orders().values()) {
            for (OrderLine line : order.items()) {
                ProductSales previous = products.get(line.productId());
                int units = line.quantity() + (previous == null ? 0 : previous.unitsSold());
                BigDecimal amount = line.lineTotal().add(previous == null ? BigDecimal.ZERO : previous.revenue());
                products.put(line.productId(), new ProductSales(line.productId(), line.productName(), units, amount));
            }
        }
        List<ProductSales> topProducts = products.values().stream()
                .sorted(Comparator.comparingInt(ProductSales::unitsSold).reversed()).limit(5).toList();
        return new SalesReport(from, to, orders.size(), revenue, average, topProducts);
    }
}

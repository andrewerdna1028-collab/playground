package com.example.playground.repository;

import com.example.playground.domain.StoreModels.CartLine;
import com.example.playground.domain.StoreModels.Customer;
import com.example.playground.domain.StoreModels.Order;
import com.example.playground.domain.StoreModels.Product;
import com.example.playground.domain.StoreModels.Promotion;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class StoreRepository {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final Map<Long, Customer> customers = new ConcurrentHashMap<>();
    private final Map<Long, List<CartLine>> carts = new ConcurrentHashMap<>();
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Promotion> promotions = new ConcurrentHashMap<>();
    private final AtomicLong productIds = new AtomicLong();
    private final AtomicLong customerIds = new AtomicLong();
    private final AtomicLong orderIds = new AtomicLong();

    public StoreRepository() {
        Instant now = Instant.now();
        putProduct("BK-100", "Java in Practice", "A practical guide to Java services", "Books", "39.90", 40, now);
        putProduct("KB-210", "Mechanical Keyboard", "Compact wireless keyboard", "Electronics", "89.00", 18, now);
        putProduct("MUG-03", "Ceramic Mug", "Matte ceramic coffee mug", "Home", "12.50", 75, now);
        putProduct("BAG-55", "Canvas Tote", "Reusable cotton tote bag", "Accessories", "18.00", 30, now);
        putProduct("HD-700", "Studio Headphones", "Over-ear monitoring headphones", "Electronics", "129.00", 9, now);
        putCustomer("Alice Chen", "alice@example.com", "13800001001", now);
        putCustomer("Bo Wang", "bo@example.com", "13800001002", now);
        putCustomer("Casey Lee", "casey@example.com", "13800001003", now);
        promotions.put("WELCOME10", new Promotion("WELCOME10", "PERCENT", new BigDecimal("10"),
                new BigDecimal("20.00"), new BigDecimal("50.00"), 500, 0, true,
                now.minusSeconds(86400), now.plusSeconds(86400L * 365)));
    }

    private void putProduct(String sku, String name, String description, String category,
                            String price, int stock, Instant now) {
        long id = productIds.incrementAndGet();
        products.put(id, new Product(id, sku, name, description, category,
                new BigDecimal(price), stock, true, now, now));
    }

    private void putCustomer(String name, String email, String phone, Instant now) {
        long id = customerIds.incrementAndGet();
        customers.put(id, new Customer(id, name, email, phone, true, now, now));
    }

    public Map<Long, Product> products() { return products; }
    public Map<Long, Customer> customers() { return customers; }
    public Map<Long, List<CartLine>> carts() { return carts; }
    public Map<Long, Order> orders() { return orders; }
    public Map<String, Promotion> promotions() { return promotions; }
    public long nextProductId() { return productIds.incrementAndGet(); }
    public long nextCustomerId() { return customerIds.incrementAndGet(); }
    public long nextOrderId() { return orderIds.incrementAndGet(); }
}

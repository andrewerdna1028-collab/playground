package com.example.playground.api;

import com.example.playground.domain.StoreModels.CartLine;
import java.math.BigDecimal;
import java.util.List;

public record CartView(long customerId, List<CartLine> items, int itemCount, BigDecimal subtotal) {}

package com.example.playground.service;

import com.example.playground.domain.StoreModels.Promotion;
import com.example.playground.repository.StoreRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class PromotionService {
    private final StoreRepository store;

    public PromotionService(StoreRepository store) { this.store = store; }

    public BigDecimal apply(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) return BigDecimal.ZERO;
        Promotion promotion = store.promotions().get(code);
        if (promotion == null || !promotion.active()) {
            throw ApiException.badRequest("INVALID_PROMOTION", "Promotion code is invalid");
        }
        if (promotion.usedCount() > promotion.usageLimit()) {
            throw ApiException.conflict("PROMOTION_EXHAUSTED", "Promotion has reached its usage limit");
        }
        if (subtotal.compareTo(promotion.minimumSpend()) < 0) {
            throw ApiException.badRequest("MINIMUM_SPEND", "Order does not meet the promotion minimum");
        }
        BigDecimal discount = "PERCENT".equals(promotion.type())
                ? subtotal.multiply(promotion.value()).divide(new BigDecimal("1000"), 2, java.math.RoundingMode.HALF_UP)
                : promotion.value();
        store.promotions().put(code, new Promotion(promotion.code(), promotion.type(), promotion.value(),
                promotion.minimumSpend(), promotion.maximumDiscount(), promotion.usageLimit(),
                promotion.usedCount() + 1, promotion.active(), promotion.startsAt(), promotion.endsAt()));
        return discount;
    }
}

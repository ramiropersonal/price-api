package com.prices.strategy;

import com.prices.model.Price;
import com.prices.service.strategy.HighestPrioritySelectionStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class HighestPrioritySelectionStrategyTest {

    private final HighestPrioritySelectionStrategy strategy = new HighestPrioritySelectionStrategy();

    @Test
    void whenMultipleCandidates_returnsHighestPriority() {
        Price low = buildPrice(0, new BigDecimal("35.50"), 1);
        Price high = buildPrice(1, new BigDecimal("25.45"), 2);

        Optional<Price> result = strategy.select(List.of(low, high));

        assertThat(result).isPresent();
        assertThat(result.get().getPriceList()).isEqualTo(2);
    }

    @Test
    void whenSingleCandidate_returnsThatCandidate() {
        Price only = buildPrice(0, new BigDecimal("35.50"), 1);

        Optional<Price> result = strategy.select(List.of(only));

        assertThat(result).isPresent();
        assertThat(result.get().getPriceList()).isEqualTo(1);
    }

    @Test
    void whenNoCandidates_returnsEmpty() {
        Optional<Price> result = strategy.select(List.of());

        assertThat(result).isEmpty();
    }

    private Price buildPrice(int priority, BigDecimal amount, int priceList) {
        var p = new Price();
        setField(p, "priority", priority);
        setField(p, "price", amount);
        setField(p, "priceList", priceList);
        setField(p, "brandId", 1);
        setField(p, "productId", 35455);
        setField(p, "startDate", LocalDateTime.now());
        setField(p, "endDate", LocalDateTime.now().plusHours(1));
        setField(p, "currency", "EUR");
        return p;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

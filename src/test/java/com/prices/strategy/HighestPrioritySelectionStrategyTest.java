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
        return new Price(1, LocalDateTime.now(), LocalDateTime.now().plusHours(1),
                priceList, 35455, priority, amount, "EUR");
    }
}

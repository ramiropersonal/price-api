package com.prices.service.strategy;

import com.prices.model.Price;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class HighestPrioritySelectionStrategy implements PriceSelectionStrategy {

    @Override
    public Optional<Price> select(List<Price> candidates) {
        return candidates.stream()
                .max(Comparator.comparingInt(Price::getPriority));
    }
}

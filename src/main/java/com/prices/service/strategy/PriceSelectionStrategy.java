package com.prices.service.strategy;

import com.prices.model.Price;

import java.util.List;
import java.util.Optional;

public interface PriceSelectionStrategy {
    Optional<Price> select(List<Price> candidates);
}

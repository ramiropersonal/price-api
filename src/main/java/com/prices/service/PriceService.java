package com.prices.service;

import com.prices.dto.PriceResponse;
import com.prices.repository.PriceRepository;
import com.prices.service.strategy.PriceSelectionStrategy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PriceService {

    private final PriceRepository priceRepository;
    private final PriceSelectionStrategy selectionStrategy;

    public PriceService(PriceRepository priceRepository, PriceSelectionStrategy selectionStrategy) {
        this.priceRepository = priceRepository;
        this.selectionStrategy = selectionStrategy;
    }

    public Optional<PriceResponse> getApplicablePrice(Integer brandId, Integer productId, LocalDateTime date) {
        var candidates = priceRepository.findApplicablePrices(brandId, productId, date);
        return selectionStrategy.select(candidates).map(PriceResponse::from);
    }
}

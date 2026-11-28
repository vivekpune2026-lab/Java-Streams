package com.example.streams.dto;

import com.example.streams.model.Product;

import java.math.BigDecimal;
import java.util.Map;

public record ProductAnalytics(
        long totalProducts,
        BigDecimal averagePrice,
        Map<String, Long> productsByCategory,
        Product highestPricedProduct
) {
}

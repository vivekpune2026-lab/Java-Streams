package com.example.streams.service;

import com.example.streams.dto.ProductRequest;
import com.example.streams.exception.ProductNotFoundException;
import com.example.streams.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    private final ProductService productService = new ProductService();

    @Test
    void filtersAndSortsProductsUsingStreams() {
        List<Product> products = productService.findAll(
                "electronics", new BigDecimal("100"), null, "price", "asc");

        assertEquals(List.of(2L, 1L), products.stream().map(Product::id).toList());
    }

    @Test
    void groupsAndSummarizesProductsUsingStreams() {
        var analytics = productService.getAnalytics();

        assertEquals(6, analytics.totalProducts());
        assertEquals(new BigDecimal("343.57"), analytics.averagePrice());
        assertEquals(2L, analytics.productsByCategory().get("Electronics"));
        assertEquals("Laptop", analytics.highestPricedProduct().name());
    }

    @Test
    void rejectsUnsupportedSortFields() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.findAll(null, null, null, "unknown", "asc"));
    }

    @Test
    void missingProductRaisesNotFoundException() {
        assertThrows(ProductNotFoundException.class, () -> productService.findById(999));
    }

    @Test
    void createsAndDeletesProducts() {
        Product created = productService.create(
                new ProductRequest("  Notebook  ", "  Office  ", new BigDecimal("5.50")));

        assertEquals("Notebook", created.name());
        assertEquals("Office", created.category());
        assertEquals(created, productService.findById(created.id()));

        productService.delete(created.id());
        assertThrows(ProductNotFoundException.class, () -> productService.findById(created.id()));
    }
}

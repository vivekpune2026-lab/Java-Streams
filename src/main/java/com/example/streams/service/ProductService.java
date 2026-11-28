package com.example.streams.service;

import com.example.streams.dto.ProductAnalytics;
import com.example.streams.dto.ProductRequest;
import com.example.streams.exception.ProductNotFoundException;
import com.example.streams.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public ProductService() {
        addSeedProduct("Laptop", "Electronics", "1299.99");
        addSeedProduct("Headphones", "Electronics", "199.99");
        addSeedProduct("Clean Code", "Books", "42.50");
        addSeedProduct("Standing Desk", "Home", "399.00");
        addSeedProduct("Yoga Mat", "Sports", "29.99");
        addSeedProduct("Coffee Grinder", "Home", "89.95");
    }

    public List<Product> findAll(String category, BigDecimal minPrice, BigDecimal maxPrice,
                                 String sortBy, String direction) {
        Comparator<Product> comparator = comparatorFor(sortBy);
        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException("direction must be 'asc' or 'desc'");
        }

        Stream<Product> matchingProducts = products.values().stream();
        if (category != null && !category.isBlank()) {
            matchingProducts = matchingProducts.filter(product ->
                    product.category().equalsIgnoreCase(category));
        }
        if (minPrice != null) {
            matchingProducts = matchingProducts.filter(product -> product.price().compareTo(minPrice) >= 0);
        }
        if (maxPrice != null) {
            matchingProducts = matchingProducts.filter(product -> product.price().compareTo(maxPrice) <= 0);
        }

        return matchingProducts.sorted(comparator).toList();
    }

    public Product findById(long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public Product create(ProductRequest request) {
        long id = nextId.incrementAndGet();
        Product product = toProduct(id, request);
        products.put(id, product);
        return product;
    }

    public Product update(long id, ProductRequest request) {
        Product updated = products.computeIfPresent(id, (ignored, existing) -> toProduct(id, request));
        if (updated == null) {
            throw new ProductNotFoundException(id);
        }
        return updated;
    }

    public void delete(long id) {
        if (products.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }

    public List<String> findCategories() {
        return products.values().stream()
                .map(Product::category)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public ProductAnalytics getAnalytics() {
        List<Product> snapshot = List.copyOf(products.values());
        BigDecimal averagePrice = snapshot.stream()
                .map(Product::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(snapshot.size(), 1)), 2, RoundingMode.HALF_UP);

        Map<String, Long> productsByCategory = snapshot.stream()
                .collect(Collectors.groupingBy(Product::category, java.util.TreeMap::new, Collectors.counting()));
        Product highestPricedProduct = snapshot.stream()
                .max(Comparator.comparing(Product::price))
                .orElse(null);

        return new ProductAnalytics(snapshot.size(), averagePrice, productsByCategory, highestPricedProduct);
    }

    private Comparator<Product> comparatorFor(String sortBy) {
        return switch (sortBy.toLowerCase(Locale.ROOT)) {
            case "id" -> Comparator.comparingLong(Product::id);
            case "name" -> Comparator.comparing(Product::name, String.CASE_INSENSITIVE_ORDER)
                    .thenComparingLong(Product::id);
            case "category" -> Comparator.comparing(Product::category, String.CASE_INSENSITIVE_ORDER)
                    .thenComparingLong(Product::id);
            case "price" -> Comparator.comparing(Product::price).thenComparingLong(Product::id);
            default -> throw new IllegalArgumentException("sortBy must be one of: id, name, category, price");
        };
    }

    private void addSeedProduct(String name, String category, String price) {
        long id = nextId.incrementAndGet();
        products.put(id, new Product(id, name, category, new BigDecimal(price)));
    }

    private Product toProduct(long id, ProductRequest request) {
        return new Product(id, request.name().trim(), request.category().trim(), request.price());
    }
}

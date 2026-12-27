package com.smartoms.showcase.product.dto;

import com.smartoms.showcase.product.entity.ShowcaseProduct;
import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        String category,
        String imageUrl,
        String imageColor,
        BigDecimal rating,
        Integer reviewCount,
        String badge,
        boolean featured,
        List<ProductSpecificationDto> specifications) {

    public static ProductDto from(ShowcaseProduct product) {
        List<ProductSpecificationDto> specifications = product.getSpecifications().stream()
                .map(specification -> new ProductSpecificationDto(specification.getLabel(), specification.getValue()))
                .toList();
        return new ProductDto(product.getId(), product.getName(), product.getDescription(), product.getPrice(),
                product.getQuantity(), product.getCategory(), product.getImageUrl(), product.getImageColor(),
                product.getRating(), product.getReviewCount(), product.getBadge(), product.isFeatured(), specifications);
    }
}

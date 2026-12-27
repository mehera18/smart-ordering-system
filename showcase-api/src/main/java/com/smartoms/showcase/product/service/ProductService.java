package com.smartoms.showcase.product.service;

import com.smartoms.showcase.product.dto.ProductDto;
import com.smartoms.showcase.product.entity.ShowcaseProduct;
import com.smartoms.showcase.product.repository.ProductRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDto> findProducts(String search, String category) {
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        String selectedCategory = category == null ? "" : category.trim();
        return productRepository.findAll().stream()
                .filter(product -> query.isEmpty() || (product.getName() + " " + product.getDescription() + " "
                        + product.getCategory()).toLowerCase(Locale.ROOT).contains(query))
                .filter(product -> selectedCategory.isEmpty() || selectedCategory.equalsIgnoreCase(product.getCategory()))
                .sorted(Comparator.comparing(ShowcaseProduct::isFeatured).reversed()
                        .thenComparing(ShowcaseProduct::getName))
                .map(ProductDto::from)
                .toList();
    }

    public ProductDto findById(Long id) {
        return productRepository.findById(id)
                .map(ProductDto::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }
}

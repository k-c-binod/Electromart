package com.electromart.service;

import com.electromart.entity.Category;
import com.electromart.entity.Product;
import com.electromart.repository.CategoryRepository;
import com.electromart.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public Page<Product> getActiveProducts(int page, int size, String sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return productRepository.findByActiveTrue(pageable);
    }

    public Page<Product> filterProducts(Long categoryId, BigDecimal minPrice,
                                         BigDecimal maxPrice, String brand,
                                         String query, int page, int size, String sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return productRepository.filterProducts(categoryId, minPrice, maxPrice, brand, query, pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrueAndActiveTrue();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<String> getAllBrands() {
        return productRepository.findAllBrands();
    }

    @Transactional
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        Sort s = switch (sort != null ? sort : "newest") {
            case "price_asc"  -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "name_asc"   -> Sort.by("name").ascending();
            default           -> Sort.by("createdAt").descending();
        };
        return PageRequest.of(page, size, s);
    }
}

package com.electromart.controller;

import com.electromart.entity.Product;
import com.electromart.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        model.addAttribute("categories", productService.getAllCategories());
        return "index";
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) Long category,
                           @RequestParam(required = false) BigDecimal minPrice,
                           @RequestParam(required = false) BigDecimal maxPrice,
                           @RequestParam(required = false) String brand,
                           @RequestParam(required = false) String query,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "12") int size,
                           @RequestParam(defaultValue = "newest") String sort,
                           Model model) {
        Page<Product> products = productService.filterProducts(
                category, minPrice, maxPrice, brand, query, page, size, sort);
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("brands", productService.getAllBrands());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("query", query);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", page);
        return "product/list";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", productService.getAllCategories());
        return "product/detail";
    }

    @GetMapping("/search")
    public String search(@RequestParam String query,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        Page<Product> products = productService.filterProducts(
                null, null, null, null, query, page, 12, "newest");
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("brands", productService.getAllBrands());
        model.addAttribute("query", query);
        model.addAttribute("currentPage", page);
        return "product/list";
    }
}

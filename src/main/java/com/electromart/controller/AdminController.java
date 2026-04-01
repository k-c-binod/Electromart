package com.electromart.controller;

import com.electromart.entity.*;
import com.electromart.repository.OrderRepository;
import com.electromart.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;
    private final OrderRepository orderRepository;

    // ─── Dashboard ───────────────────────────────────────────────
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productService.getActiveProducts(0, 1000, "newest").getTotalElements());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalRevenue", orderRepository.getTotalRevenue());
        model.addAttribute("pendingOrders", orderRepository.countPendingOrders());
        model.addAttribute("recentOrders", orderService.getAllOrders(0, 5).getContent());
        return "admin/dashboard";
    }

    // ─── Products ────────────────────────────────────────────────
    @GetMapping("/products")
    public String products(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Product> products = productService.getActiveProducts(page, 15, "newest");
        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam Long categoryId,
                              RedirectAttributes redirectAttributes) {
        try {
            productService.getAllCategories().stream()
                    .filter(c -> c.getId().equals(categoryId))
                    .findFirst().ifPresent(product::setCategory);
            if (product.getActive() == null) product.setActive(true);
            if (product.getFeatured() == null) product.setFeatured(false);
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "Product saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted.");
        return "redirect:/admin/products";
    }

    // ─── Categories ──────────────────────────────────────────────
    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("newCategory", new Category());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        productService.saveCategory(category);
        redirectAttributes.addFlashAttribute("success", "Category saved!");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteCategory(id);
        redirectAttributes.addFlashAttribute("success", "Category deleted.");
        return "redirect:/admin/categories";
    }

    // ─── Orders ──────────────────────────────────────────────────
    @GetMapping("/orders")
    public String orders(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("orders", orderService.getAllOrders(page, 15));
        model.addAttribute("currentPage", page);
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getAllOrders(0, 1000).getContent()
                .stream().filter(o -> o.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RuntimeException("Order not found")));
        return "admin/order-detail";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Order status updated.");
        return "redirect:/admin/orders/" + id;
    }

    // ─── Users ───────────────────────────────────────────────────
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin/users";
    }
}

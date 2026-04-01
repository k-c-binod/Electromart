package com.electromart.controller;

import com.electromart.dto.CheckoutDto;
import com.electromart.entity.*;
import com.electromart.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    private User getUser(UserDetails ud) {
        return userService.getUserByEmail(ud.getUsername());
    }

    @GetMapping("/checkout")
    public String checkoutPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        Cart cart = cartService.getOrCreateCart(user.getId());
        if (cart.getItems().isEmpty()) return "redirect:/cart";
        model.addAttribute("cart", cart);
        model.addAttribute("user", user);
        model.addAttribute("checkoutDto", CheckoutDto.builder()
                .address(user.getAddress())
                .city(user.getCity())
                .pincode(user.getPincode())
                .phone(user.getPhone())
                .build());
        return "order/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                             @Valid @ModelAttribute CheckoutDto checkoutDto,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes) {
        User user = getUser(userDetails);
        if (result.hasErrors()) {
            Cart cart = cartService.getOrCreateCart(user.getId());
            model.addAttribute("cart", cart);
            model.addAttribute("user", user);
            return "order/checkout";
        }
        try {
            Order order = orderService.placeOrder(user.getId(), checkoutDto);
            redirectAttributes.addFlashAttribute("success",
                    "Order placed successfully! Order #" + order.getOrderNumber());
            return "redirect:/orders/" + order.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        List<Order> orders = orderService.getUserOrders(user.getId());
        model.addAttribute("orders", orders);
        return "order/list";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long id, Model model) {
        User user = getUser(userDetails);
        Order order = orderService.getOrderByIdAndUser(id, user.getId());
        model.addAttribute("order", order);
        return "order/detail";
    }
}

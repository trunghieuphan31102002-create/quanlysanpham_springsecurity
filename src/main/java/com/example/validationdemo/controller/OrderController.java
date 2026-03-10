package com.example.validationdemo.controller;

import com.example.validationdemo.model.Cart;
import com.example.validationdemo.model.Order;
import com.example.validationdemo.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String myOrders(Authentication auth, Model model) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        List<Order> orders = isAdmin
                ? orderService.getAllOrders()
                : orderService.getOrdersByUser(auth.getName());
        model.addAttribute("orders", orders);
        model.addAttribute("isAdmin", isAdmin);
        return "order/list";
    }

    @PostMapping("/place")
    public String placeOrder(HttpSession session, Authentication auth,
                             RedirectAttributes redirectAttributes) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng trống!");
            return "redirect:/cart";
        }
        orderService.placeOrder(cart, auth.getName());
        session.removeAttribute("cart");
        redirectAttributes.addFlashAttribute("message", "Đặt hàng thành công!");
        return "redirect:/orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Authentication auth, Model model) {
        Optional<Order> orderOpt = orderService.getOrderById(id);
        if (orderOpt.isEmpty()) return "redirect:/orders";

        Order order = orderOpt.get();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !order.getUsername().equals(auth.getName())) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("isAdmin", isAdmin);
        return "order/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            orderService.updateStatus(id, status);
        }
        return "redirect:/orders/" + id;
    }
}

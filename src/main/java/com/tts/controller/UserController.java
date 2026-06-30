package com.tts.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.tts.dto.CartItemDTO;
import com.tts.dto.OrderDTO;
import com.tts.service.CartService;
import com.tts.service.OrderService;
import com.tts.service.ProductService;

@Controller
@RequestMapping("/user")
public class UserController {
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;

    public UserController(ProductService productService, CartService cartService, OrderService orderService) {
        this.productService = productService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.getEnabledProducts());
        return "user/products";
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        return "user/cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@ModelAttribute CartItemDTO cartItemDto) {
        cartService.addToCart(cartItemDto);
        return "redirect:/user/cart";
    }

    @PostMapping("/cart/update")
    public String updateCartItem(@RequestParam Long productId, @RequestParam Integer quantity) {
        cartService.updateCartItem(productId, quantity);
        return "redirect:/user/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId) {
        cartService.removeFromCart(productId);
        return "redirect:/user/cart";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getOrdersForCurrentUser());
        return "user/orders";
    }

    @PostMapping("/orders")
    public String placeOrder() {
        OrderDTO orderDto = new OrderDTO();
        List<CartItemDTO> cartItemDtos = new ArrayList<>();
        for (var item : cartService.getCartItems()) {
            CartItemDTO dto = new CartItemDTO();
            dto.setProductId(item.getProduct().getId());
            dto.setQuantity(item.getQuantity());
            cartItemDtos.add(dto);
        }
        orderDto.setCartItems(cartItemDtos);
        orderService.placeOrder(orderDto);
        return "redirect:/user/orders";
    }
}

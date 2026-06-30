package com.tts.service;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tts.dto.CartItemDTO;
import com.tts.dto.OrderDTO;
import com.tts.entity.Cart;
import com.tts.entity.Order;
import com.tts.entity.OrderItem;
import com.tts.entity.Product;
import com.tts.entity.User;
import com.tts.exception.InsufficientInventoryException;
import com.tts.exception.ProductNotFoundException;
import com.tts.repository.OrderRepository;
import com.tts.repository.ProductRepository;


@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final UserService userService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        CartService cartService, UserService userService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
        this.userService = userService;
    }

    @Transactional
    public Order placeOrder(OrderDTO orderDto) {
        User user = userService.getCurrentUser();
        Order order = new Order();
        order.setUser(user);
        order.setOrderItems(new ArrayList<>());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemDTO itemDto : orderDto.getCartItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found"));

            if (product.getQuantity() < itemDto.getQuantity()) {
                throw new InsufficientInventoryException(
                        "Insufficient inventory for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            order.getOrderItems().add(orderItem);

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            product.setQuantity(product.getQuantity() - itemDto.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        Cart cart = cartService.getOrCreateCartForCurrentUser();
        cart.getCartItems().clear();
        cartService.updateCart(cart);

        return order;
    }

    public List<Order> getOrdersForCurrentUser() {
        User user = userService.getCurrentUser();
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }
}



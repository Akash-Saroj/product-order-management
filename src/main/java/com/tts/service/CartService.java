package com.tts.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tts.dto.CartItemDTO;
import com.tts.entity.Cart;
import com.tts.entity.CartItem;
import com.tts.entity.Product;
import com.tts.entity.User;
import com.tts.exception.ProductNotFoundException;
import com.tts.repository.CartRepository;
import com.tts.repository.ProductRepository;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    public CartService(CartRepository cartRepository, ProductRepository productRepository, UserService userService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userService = userService;
    }

    public Cart getOrCreateCartForCurrentUser() {
        User user = userService.getCurrentUser();
        Optional<Cart> cartOpt = cartRepository.findByUser(user);
        if (cartOpt.isPresent()) {
            return cartOpt.get();
        } else {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        }
    }

    @Transactional
    public void addToCart(CartItemDTO cartItemDto) {
        Product product = productRepository.findById(cartItemDto.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        Cart cart = getOrCreateCartForCurrentUser();

        Optional<CartItem> existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + cartItemDto.getQuantity());
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(cartItemDto.getQuantity());
            cart.getCartItems().add(newItem);
        }
        cartRepository.save(cart);
    }

    @Transactional
    public void updateCartItem(Long productId, Integer quantity) {
        Cart cart = getOrCreateCartForCurrentUser();
        CartItem item = cart.getCartItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product not in cart"));
        if (quantity <= 0) {
            cart.getCartItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }
        cartRepository.save(cart);
    }

    @Transactional
    public void removeFromCart(Long productId) {
        Cart cart = getOrCreateCartForCurrentUser();
        cart.getCartItems().removeIf(item -> item.getProduct().getId().equals(productId));
        cartRepository.save(cart);
    }

    public List<CartItem> getCartItems() {
        Cart cart = getOrCreateCartForCurrentUser();
        return cart.getCartItems();
    }

    // Add this missing method
    @Transactional
    public void updateCart(Cart cart) {
        cartRepository.save(cart);
    }
}



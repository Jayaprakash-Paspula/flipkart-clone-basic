package com.example.flipkartclone.controller;

import com.example.flipkartclone.dto.CartDTO;
import com.example.flipkartclone.service.CartService;
import com.example.flipkartclone.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('USER')")
public class CartController {
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    @Autowired
    private CartService cartService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<CartDTO> getCart() {
        logger.info("Fetching cart");
        Long userId = authService.getCurrentUser().getId();
        return new ResponseEntity<>(cartService.getCart(userId), HttpStatus.OK);
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<CartDTO> addToCart(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer quantity) {
        logger.info("Adding product {} to cart with quantity {}", productId, quantity);
        Long userId = authService.getCurrentUser().getId();
        return new ResponseEntity<>(cartService.addToCart(userId, productId, quantity), HttpStatus.OK);
    }

    @PutMapping("/update/{cartItemId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        logger.info("Updating cart item {} with quantity {}", cartItemId, quantity);
        Long userId = authService.getCurrentUser().getId();
        return new ResponseEntity<>(cartService.updateCartItem(userId, cartItemId, quantity), HttpStatus.OK);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<CartDTO> removeFromCart(@PathVariable Long cartItemId) {
        logger.info("Removing cart item {}", cartItemId);
        Long userId = authService.getCurrentUser().getId();
        return new ResponseEntity<>(cartService.removeFromCart(userId, cartItemId), HttpStatus.OK);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart() {
        logger.info("Clearing cart");
        Long userId = authService.getCurrentUser().getId();
        cartService.clearCart(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}


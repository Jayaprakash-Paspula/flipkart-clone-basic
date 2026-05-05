package com.example.flipkartclone.service;

import com.example.flipkartclone.dto.CartDTO;
import com.example.flipkartclone.dto.CartItemDTO;
import com.example.flipkartclone.entity.Cart;
import com.example.flipkartclone.entity.CartItem;
import com.example.flipkartclone.entity.Product;
import com.example.flipkartclone.entity.User;
import com.example.flipkartclone.exception.BadRequestException;
import com.example.flipkartclone.exception.ResourceNotFoundException;
import com.example.flipkartclone.repository.CartItemRepository;
import com.example.flipkartclone.repository.CartRepository;
import com.example.flipkartclone.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuthService authService;

    public CartDTO getCart(Long userId) {
        logger.info("Fetching cart for user: {}", userId);

        Cart cart = getOrCreateCart(userId);
        return convertToDTO(cart);
    }

    public CartDTO addToCart(Long userId, Long productId, Integer quantity) {
        logger.info("Adding product {} to cart with quantity {}", productId, quantity);

        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }

        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (!product.getActive()) {
            throw new BadRequestException("Product is not available");
        }

        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock available");
        }

        Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + quantity;

            if (product.getStockQuantity() < newQuantity) {
                throw new BadRequestException("Insufficient stock available");
            }

            cartItem.setQuantity(newQuantity);
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();
        }

        cartItemRepository.save(cartItem);
        logger.info("Product added to cart successfully");

        return getCart(userId);
    }

    public CartDTO updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        logger.info("Updating cart item {} with quantity {}", cartItemId, quantity);

        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }

        Cart cart = getOrCreateCart(userId);

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to this cart");
        }

        Product product = cartItem.getProduct();
        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock available");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        logger.info("Cart item updated successfully");
        return getCart(userId);
    }

    public CartDTO removeFromCart(Long userId, Long cartItemId) {
        logger.info("Removing cart item {} from cart", cartItemId);

        Cart cart = getOrCreateCart(userId);

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to this cart");
        }

        cartItemRepository.delete(cartItem);

        logger.info("Cart item removed successfully");
        return getCart(userId);
    }

    public void clearCart(Long userId) {
        logger.info("Clearing cart for user: {}", userId);

        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);

        logger.info("Cart cleared successfully");
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = authService.getUserById(userId);
                    Cart cart = Cart.builder().user(user).build();
                    return cartRepository.save(cart);
                });
    }

    private CartDTO convertToDTO(Cart cart) {
        List<CartItemDTO> items = cart.getItems().stream()
                .map(item -> CartItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImage(item.getProduct().getImageUrl())
                        .productPrice(item.getProduct().getFinalPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(items)
                .totalPrice(cart.getTotalPrice())
                .totalItems(cart.getTotalItems())
                .build();
    }
}


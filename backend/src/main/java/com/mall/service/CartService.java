package com.mall.service;

import com.mall.dto.CartItemDTO;
import com.mall.dto.CartItemRequest;
import com.mall.entity.CartItem;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.repository.CartItemRepository;
import com.mall.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<CartItemDTO> getCartItems() {
        User user = userService.getCurrentUserEntity();
        return cartItemRepository.findByUserId(user.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CartItemDTO> getAllCartItems() {
        return cartItemRepository.findAll().stream()
                .map(item -> {
                    CartItemDTO dto = convertToDTO(item);
                    // Append user info for admin view
                    dto.setUserId(item.getUser().getId());
                    dto.setUsername(item.getUser().getUsername());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public CartItemDTO addToCart(CartItemRequest request) {
        User user = userService.getCurrentUserEntity();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("库存不足");
        }

        // Check if item already exists in cart
        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(user.getId(), request.getProductId())
                .orElse(null);

        if (cartItem != null) {
            // Update quantity
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("库存不足");
            }
            cartItem.setQuantity(newQuantity);
        } else {
            // Create new cart item
            cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
        }

        cartItem = cartItemRepository.save(cartItem);
        return convertToDTO(cartItem);
    }

    @Transactional
    public CartItemDTO updateCartItem(Long id, Integer quantity) {
        User user = userService.getCurrentUserEntity();
        CartItem cartItem = cartItemRepository.findByIdWithProduct(id)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));

        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作此购物车项");
        }

        if (cartItem.getProduct().getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        cartItem.setQuantity(quantity);
        cartItem = cartItemRepository.save(cartItem);
        return convertToDTO(cartItem);
    }

    @Transactional
    public void removeFromCart(Long id) {
        User user = userService.getCurrentUserEntity();
        CartItem cartItem = cartItemRepository.findByIdWithProduct(id)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));

        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作此购物车项");
        }

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void clearCart() {
        User user = userService.getCurrentUserEntity();
        cartItemRepository.deleteByUserId(user.getId());
    }

    public int getCartItemCount() {
        User user = userService.getCurrentUserEntity();
        return cartItemRepository.countByUserId(user.getId());
    }

    public List<CartItem> getCartItemsByIds(List<Long> ids) {
        User user = userService.getCurrentUserEntity();
        return ids.stream()
                .map(id -> {
                    CartItem item = cartItemRepository.findByIdWithProduct(id)
                            .orElseThrow(() -> new RuntimeException("购物车项不存在: " + id));
                    if (!item.getUser().getId().equals(user.getId())) {
                        throw new RuntimeException("无权操作此购物车项: " + id);
                    }
                    return item;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeCartItems(List<Long> productIds) {
        User user = userService.getCurrentUserEntity();
        cartItemRepository.deleteByUserIdAndProductIds(user.getId(), productIds);
    }

    private CartItemDTO convertToDTO(CartItem cartItem) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setProductId(cartItem.getProduct().getId());
        dto.setProductName(cartItem.getProduct().getName());
        dto.setProductImage(cartItem.getProduct().getImageUrl());
        dto.setProductPrice(cartItem.getProduct().getPrice());
        dto.setProductStock(cartItem.getProduct().getStock());
        dto.setQuantity(cartItem.getQuantity());
        dto.setSubtotal(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        dto.setCreatedAt(cartItem.getCreatedAt());
        return dto;
    }
}

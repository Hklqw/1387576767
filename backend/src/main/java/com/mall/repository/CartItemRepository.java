package com.mall.repository;

import com.mall.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @Query("SELECT c FROM CartItem c LEFT JOIN FETCH c.product p LEFT JOIN FETCH p.category WHERE c.user.id = :userId")
    List<CartItem> findByUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM CartItem c LEFT JOIN FETCH c.product p LEFT JOIN FETCH p.category WHERE c.user.id = :userId AND c.product.id = :productId")
    Optional<CartItem> findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Query("SELECT c FROM CartItem c LEFT JOIN FETCH c.product p LEFT JOIN FETCH p.category LEFT JOIN FETCH c.user WHERE c.id = :id")
    Optional<CartItem> findByIdWithProduct(@Param("id") Long id);

    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.user.id = :userId AND c.product.id IN :productIds")
    void deleteByUserIdAndProductIds(@Param("userId") Long userId, @Param("productIds") List<Long> productIds);

    int countByUserId(Long userId);
}

package com.mall.repository;

import com.mall.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.status = :status")
        Page<Product> findByStatus(@Param("status") Integer status, Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.category.id = :categoryId")
        Page<Product> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.category.id = :categoryId AND p.status = :status")
        Page<Product> findByCategoryIdAndStatus(@Param("categoryId") Long categoryId, @Param("status") Integer status,
                        Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
        Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE (p.name LIKE %:keyword% OR p.description LIKE %:keyword%) AND p.status = :status")
        Page<Product> searchByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") Integer status,
                        Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category")
        Page<Product> findAllWithCategory(Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.id = :id")
        Optional<Product> findByIdWithCategory(@Param("id") Long id);

        List<Product> findByStockLessThan(Integer stock);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.stock <= :threshold AND p.status = 1")
        List<Product> findLowStockProducts(@Param("threshold") Integer threshold);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.sellerId = :sellerId")
        Page<Product> findBySellerId(@Param("sellerId") Long sellerId, Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.sellerId = :sellerId AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
        Page<Product> findBySellerIdAndKeyword(@Param("sellerId") Long sellerId, @Param("keyword") String keyword,
                        Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.sellerType = :sellerType")
        Page<Product> findBySellerType(@Param("sellerType") String sellerType, Pageable pageable);

        @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.sellerType = :sellerType AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
        Page<Product> findBySellerTypeAndKeyword(@Param("sellerType") String sellerType,
                        @Param("keyword") String keyword,
                        Pageable pageable);
}

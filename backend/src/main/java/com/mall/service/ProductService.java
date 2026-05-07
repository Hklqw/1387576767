package com.mall.service;

import com.mall.dto.PageDTO;
import com.mall.dto.ProductDTO;
import com.mall.dto.ProductRequest;
import com.mall.entity.Category;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.repository.CategoryRepository;
import com.mall.repository.ProductRepository;
import com.mall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageDTO<ProductDTO> getProducts(String keyword, Long categoryId, Integer status, Pageable pageable) {
        return getProducts(keyword, categoryId, status, null, pageable);
    }

    @Transactional(readOnly = true)
    public PageDTO<ProductDTO> getProducts(String keyword, Long categoryId, Integer status, Long sellerId,
            Pageable pageable) {
        return getProducts(keyword, categoryId, status, sellerId, null, pageable);
    }

    @Transactional(readOnly = true)
    public PageDTO<ProductDTO> getProducts(String keyword, Long categoryId, Integer status, Long sellerId,
            String sellerType, Pageable pageable) {
        Page<Product> products;

        // If sellerId is provided, filter by seller (for merchant management view)
        if (sellerId != null) {
            if (StringUtils.hasText(keyword)) {
                products = productRepository.findBySellerIdAndKeyword(sellerId, keyword, pageable);
            } else {
                products = productRepository.findBySellerId(sellerId, pageable);
            }
        } else if (StringUtils.hasText(sellerType)) {
            // Admin filtering by seller type (OFFICIAL or MERCHANT)
            if (StringUtils.hasText(keyword)) {
                products = productRepository.findBySellerTypeAndKeyword(sellerType, keyword, pageable);
            } else {
                products = productRepository.findBySellerType(sellerType, pageable);
            }
        } else if (StringUtils.hasText(keyword)) {
            if (status != null) {
                products = productRepository.searchByKeywordAndStatus(keyword, status, pageable);
            } else {
                products = productRepository.searchByKeyword(keyword, pageable);
            }
        } else if (categoryId != null) {
            if (status != null) {
                products = productRepository.findByCategoryIdAndStatus(categoryId, status, pageable);
            } else {
                products = productRepository.findByCategoryId(categoryId, pageable);
            }
        } else if (status != null) {
            products = productRepository.findByStatus(status, pageable);
        } else {
            products = productRepository.findAllWithCategory(pageable);
        }

        return PageDTO.of(products, products.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        return convertToDTO(product);
    }

    @Transactional
    public ProductDTO createProduct(ProductRequest request) {
        Product product = new Product();
        updateProductFromRequest(product, request);

        // Set seller info based on current user role
        User currentUser = userService.getCurrentUserEntity();
        if ("MERCHANT".equals(currentUser.getRole())) {
            product.setSellerId(currentUser.getId());
            product.setSellerType("MERCHANT");
        } else {
            product.setSellerId(null);
            product.setSellerType("OFFICIAL");
        }

        product = productRepository.save(product);
        return convertToDTO(product);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        // Check ownership for merchants
        User currentUser = userService.getCurrentUserEntity();
        if ("MERCHANT".equals(currentUser.getRole())) {
            if (!currentUser.getId().equals(product.getSellerId())) {
                throw new RuntimeException("无权修改此商品");
            }
        }

        updateProductFromRequest(product, request);
        product = productRepository.save(product);
        return convertToDTO(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        // Check ownership for merchants
        User currentUser = userService.getCurrentUserEntity();
        if ("MERCHANT".equals(currentUser.getRole())) {
            if (!currentUser.getId().equals(product.getSellerId())) {
                throw new RuntimeException("无权删除此商品");
            }
        }

        productRepository.deleteById(id);
    }

    @Transactional
    public ProductDTO updateStock(Long id, Integer stock) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        product.setStock(stock);
        product = productRepository.save(product);
        return convertToDTO(product);
    }

    public List<ProductDTO> getLowStockProducts(Integer threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private void updateProductFromRequest(Product product, ProductRequest request) {
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setStatus(request.getStatus() != null ? request.getStatus() : 1);

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setImageUrl(product.getImageUrl());
        dto.setStatus(product.getStatus());
        dto.setStatusText(product.getStatus() == 1 ? "上架" : "下架");
        dto.setSellerId(product.getSellerId());
        dto.setSellerType(product.getSellerType());
        dto.setSellerTypeText("OFFICIAL".equals(product.getSellerType()) ? "官网直营" : "商家自营");

        // Get seller name for merchant products
        if (product.getSellerId() != null) {
            userRepository.findById(product.getSellerId()).ifPresent(seller -> {
                dto.setSellerName(seller.getCompanyName() != null ? seller.getCompanyName() : seller.getUsername());
            });
        } else {
            dto.setSellerName("官方旗舰店");
        }

        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }

        return dto;
    }
}

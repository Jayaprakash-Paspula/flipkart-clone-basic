package com.example.flipkartclone.service;

import com.example.flipkartclone.dto.ProductDTO;
import com.example.flipkartclone.entity.Product;
import com.example.flipkartclone.entity.Category;
import com.example.flipkartclone.exception.BadRequestException;
import com.example.flipkartclone.exception.ResourceNotFoundException;
import com.example.flipkartclone.repository.ProductRepository;
import com.example.flipkartclone.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        logger.info("Fetching all products with pagination: {}", pageable);
        Page<Product> products = productRepository.findByActiveTrue(pageable);
        return products.map(this::convertToDTO);
    }

    public Page<ProductDTO> getProductsByCategory(Long categoryId, Pageable pageable) {
        logger.info("Fetching products for category: {}", categoryId);
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        Page<Product> products = productRepository.findByActiveTrueAndCategoryId(categoryId, pageable);
        return products.map(this::convertToDTO);
    }

    public Page<ProductDTO> searchProducts(String searchTerm, Pageable pageable) {
        logger.info("Searching products with term: {}", searchTerm);
        Page<Product> products = productRepository.searchProducts(searchTerm, pageable);
        return products.map(this::convertToDTO);
    }

    public Page<ProductDTO> searchProductsByCategory(String searchTerm, Long categoryId, Pageable pageable) {
        logger.info("Searching products in category {} with term: {}", categoryId, searchTerm);
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        Page<Product> products = productRepository.searchProductsByCategory(searchTerm, categoryId, pageable);
        return products.map(this::convertToDTO);
    }

    public ProductDTO getProductById(Long id) {
        logger.info("Fetching product with id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!product.getActive()) {
            throw new ResourceNotFoundException("Product not available");
        }

        return convertToDTO(product);
    }

    public ProductDTO createProduct(ProductDTO productDTO) {
        logger.info("Creating new product: {}", productDTO.getName());

        if (productRepository.findBySku(productDTO.getSku()).isPresent()) {
            throw new BadRequestException("Product with SKU already exists: " + productDTO.getSku());
        }

        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productDTO.getCategoryId()));

        Product product = modelMapper.map(productDTO, Product.class);
        product.setCategory(category);
        product = productRepository.save(product);

        logger.info("Product created successfully with id: {}", product.getId());
        return convertToDTO(product);
    }

    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        logger.info("Updating product with id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (productDTO.getName() != null) {
            product.setName(productDTO.getName());
        }
        if (productDTO.getDescription() != null) {
            product.setDescription(productDTO.getDescription());
        }
        if (productDTO.getPrice() != null) {
            product.setPrice(productDTO.getPrice());
        }
        if (productDTO.getDiscount() != null) {
            product.setDiscount(productDTO.getDiscount());
        }
        if (productDTO.getStockQuantity() != null) {
            product.setStockQuantity(productDTO.getStockQuantity());
        }
        if (productDTO.getImageUrl() != null) {
            product.setImageUrl(productDTO.getImageUrl());
        }

        product = productRepository.save(product);

        logger.info("Product updated successfully with id: {}", product.getId());
        return convertToDTO(product);
    }

    public void deleteProduct(Long id) {
        logger.info("Deleting product with id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setActive(false);
        productRepository.save(product);

        logger.info("Product deleted successfully with id: {}", id);
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = modelMapper.map(product, ProductDTO.class);
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        return dto;
    }
}


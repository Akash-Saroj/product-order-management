package com.tts.service;


import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tts.dto.ProductDTO;
import com.tts.entity.Product;
import com.tts.exception.ProductNotFoundException;
import com.tts.repository.ProductRepository;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> getAllProducts() {
        List<Product> products = productRepository.findAll();
        List<ProductDTO> dtos = new ArrayList<>();
        for (Product p : products) {
            ProductDTO dto = new ProductDTO();
            dto.setId(p.getId());
            dto.setName(p.getName());
            dto.setDescription(p.getDescription());
            dto.setPrice(p.getPrice());
            dto.setQuantity(p.getQuantity());
            dto.setEnabled(p.getEnabled());
            dtos.add(dto);
        }
        return dtos;
    }

    public List<ProductDTO> getEnabledProducts() {
        List<Product> products = productRepository.findByEnabledTrue();
        List<ProductDTO> dtos = new ArrayList<>();
        for (Product p : products) {
            ProductDTO dto = new ProductDTO();
            dto.setId(p.getId());
            dto.setName(p.getName());
            dto.setDescription(p.getDescription());
            dto.setPrice(p.getPrice());
            dto.setQuantity(p.getQuantity());
            dto.setEnabled(p.getEnabled());
            dtos.add(dto);
        }
        return dtos;
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setEnabled(product.getEnabled());
        return dto;
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setQuantity(productDto.getQuantity());
        product.setEnabled(productDto.isEnabled());
        product = productRepository.save(product);

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setEnabled(product.getEnabled());
        return dto;
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        existing.setName(productDto.getName());
        existing.setDescription(productDto.getDescription());
        existing.setPrice(productDto.getPrice());
        existing.setQuantity(productDto.getQuantity());
        existing.setEnabled(productDto.isEnabled());
        existing = productRepository.save(existing);

        ProductDTO dto = new ProductDTO();
        dto.setId(existing.getId());
        dto.setName(existing.getName());
        dto.setDescription(existing.getDescription());
        dto.setPrice(existing.getPrice());
        dto.setQuantity(existing.getQuantity());
        dto.setEnabled(existing.getEnabled());
        return dto;
    }

    @Transactional
    public void toggleProduct(Long id, boolean enabled) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        product.setEnabled(enabled);
        productRepository.save(product);
    }
}





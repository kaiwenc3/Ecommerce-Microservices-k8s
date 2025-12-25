package com.kaiwenc3.demo.service;

import com.kaiwenc3.demo.dto.ProductRequest;
import com.kaiwenc3.demo.dto.ProductResponse;
import com.kaiwenc3.demo.entity.Product;
import com.kaiwenc3.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest productRequest) {

        Product product = updateProductFromRequest(new Product(), productRequest);
        Product savedProduct = productRepository.save(product);
        return mapProductToResponse(savedProduct);
    }

    public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest) {
        // return type is optional, so we need to handle the case where the product is not found
        return productRepository.findById(id).map(existingProduct -> {
            updateProductFromRequest(existingProduct, productRequest);
            Product savedProduct = productRepository.save(existingProduct);
            return mapProductToResponse(savedProduct);
        });
    }

    // get product by id
    public Optional<ProductResponse> getProductById(Long id) {
        return productRepository.findById(id).map(this::mapProductToResponse);
    }

    // get all the products
    public List<ProductResponse> getAllProducts() {
        List<Product> products = productRepository.findByActiveTrue();
        return products.stream().map(this::mapProductToResponse).toList();
    }

    // search product by keyword
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.searchProduct(keyword).stream()
                .map(product -> mapProductToResponse(product)).toList();
    }

    // delete product by id
    public boolean deleteProduct(Long id) {
        return productRepository.findById(id).map(product -> {
            product.setActive(false);
            productRepository.save(product);
            return true;
        }).orElse(false);
    }

    private ProductResponse mapProductToResponse(Product savedProduct) {

        ProductResponse productResponse = new ProductResponse();
        productResponse.setId(savedProduct.getId());
        productResponse.setName(savedProduct.getName());
        productResponse.setDescription(savedProduct.getDescription());
        productResponse.setPrice(savedProduct.getPrice());
        productResponse.setCategory(savedProduct.getCategory());
        productResponse.setStockQuantity(savedProduct.getStockQuantity());
        productResponse.setImageUrl(savedProduct.getImageUrl());
        productResponse.setActive(savedProduct.getActive());

        return productResponse;
    }

    private Product updateProductFromRequest(Product product, ProductRequest productRequest) {

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(productRequest.getImageUrl());


        return product;
    }

}

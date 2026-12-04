
package com.inventory.inventory_management.service;

import com.inventory.inventory_management.entity.Product;
import com.inventory.inventory_management.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    public List<Product> getAllProducts() {
    return productRepository.findAll();
}
public Optional<Product> getProductById(Long id) {
    return productRepository.findById(id);
}
public Optional<Product> updateProduct(
        Long id, Product updatedProduct) {

    return productRepository.findById(id).map(existingProduct -> {

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQuantity(updatedProduct.getQuantity());

        return productRepository.save(existingProduct);
    });
}
public boolean deleteProduct(Long id) {

    if (!productRepository.existsById(id)) {
        return false;
    }

    productRepository.deleteById(id);
    return true;
}
}

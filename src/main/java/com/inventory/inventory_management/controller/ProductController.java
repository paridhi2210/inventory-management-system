
package com.inventory.inventory_management.controller;

import com.inventory.inventory_management.entity.Product;
import com.inventory.inventory_management.service.ProductService;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.ResponseEntity;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }
    @GetMapping
public List<Product> getAllProducts() {
    return productService.getAllProducts();
}
@GetMapping("/{id}")
public ResponseEntity<Product> getProductById(
        @PathVariable Long id) {

    Optional<Product> product = productService.getProductById(id);

    if (product.isPresent()) {
        return ResponseEntity.ok(product.get());
    }

    return ResponseEntity.notFound().build();
}
@PutMapping("/{id}")
public ResponseEntity<Product> updateProduct(
        @PathVariable Long id,
        @RequestBody Product updatedProduct) {

    return productService.updateProduct(id, updatedProduct)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
}
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

    boolean deleted = productService.deleteProduct(id);

    if (deleted) {
        return ResponseEntity.noContent().build();
    }

    return ResponseEntity.notFound().build();
}
}

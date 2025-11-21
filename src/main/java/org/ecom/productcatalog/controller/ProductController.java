package org.ecom.productcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.product.dto.ProductCreateDTO;
import org.ecom.productcatalog.product.dto.ProductDTO;
import org.ecom.productcatalog.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // -------------------------
    // CREATE PRODUCT (ADMIN)
    // -------------------------
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDTO> createProduct(
            @RequestPart("meta") ProductCreateDTO dto,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {

        ProductDTO created = productService.createProduct(dto, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // -------------------------
    // UPDATE PRODUCT (ADMIN)
    // -------------------------
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @RequestPart("meta") ProductCreateDTO dto,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {

        ProductDTO updated = productService.updateProduct(id, dto, image);
        return ResponseEntity.ok(updated);
    }

    // -------------------------
    // GET ONE PRODUCT
    // -------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    // -------------------------
    // GET ALL PRODUCTS
    // -------------------------
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // -------------------------
    // DELETE PRODUCT (ADMIN)
    // -------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}

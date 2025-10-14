package org.vps.product_management.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.vps.product_management.dtos.ProductDto;
import org.vps.product_management.services.ProductService;
import org.vps.product_management.tasks.ProductTasks;


@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductTasks productTasks;

    @GetMapping
    public ResponseEntity<Page<ProductDto>> getAllProducts(@RequestParam(required = false, defaultValue = "") String keyword,
                                                           Pageable pageable) {
        return ResponseEntity.ok(productService.getAll(keyword,pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @Valid @RequestPart("produit") ProductDto dto,
            @RequestPart(value = "fichier", required = false) MultipartFile file) {
        ProductDto createdProduct = productService.create(dto, file);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestPart("produit") ProductDto dto,
            @RequestPart(value = "fichier", required = false) MultipartFile file) {
        ProductDto updatedProduct = productService.update(id, dto, file);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/test-schedule")
    public ResponseEntity<String> testSchedule() {
        productTasks.archiveExpiredProducts();
        return ResponseEntity.ok("Tâche planifiée exécutée manuellement.");
    }
}

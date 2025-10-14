package org.vps.product_management.services;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.vps.product_management.dtos.ProductDto;
import org.vps.product_management.entities.Product;
import org.vps.product_management.exceptions.ResourceNotFoundException;
import org.vps.product_management.mappers.ProductMapper;
import org.vps.product_management.repositories.ProductRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EmailService emailService;
    private Path rootLocation;

    @Value("${upload.dir}")
    public void setRootLocation(String uploadDir) {
        this.rootLocation = Paths.get(uploadDir);
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'initialiser le dossier d'upload.", e);
        }
    }

    public Page<ProductDto> getAll(String keyword,Pageable pageable) {
        Page<Product> productPage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            productPage = productRepository.findByNomContainingIgnoreCase(keyword, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(productMapper::toDto);
    }

    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id: " + id));
        return productMapper.toDto(product);
    }

    public ProductDto create(ProductDto dto, MultipartFile file) {
        Product product = productMapper.toEntity(dto);
        if (file != null && !file.isEmpty()) {
            product.setFichier(storeFile(file));
        }
        Product savedProduct = productRepository.save(product);
        emailService.sendConfirmationEmail(savedProduct, "créé");
        return productMapper.toDto(savedProduct);
    }

    public ProductDto update(Long id, ProductDto dto, MultipartFile file) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id: " + id));
        productMapper.updateEntityFromDto(dto, existingProduct);
        if (file != null && !file.isEmpty()) {
            if (existingProduct.getFichier() != null) {
                deleteFile(existingProduct.getFichier());
            }
            existingProduct.setFichier(storeFile(file));
        }
        Product updatedProduct = productRepository.save(existingProduct);
        emailService.sendConfirmationEmail(updatedProduct, "modifié");
        return productMapper.toDto(updatedProduct);
    }

    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id: " + id));;
        if (product.getFichier() != null) {
            deleteFile(product.getFichier());
        }
        emailService.sendConfirmationEmail(product, "supprimé");
        productRepository.delete(product);
    }

    private String storeFile(MultipartFile file) {
        try {
            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), this.rootLocation.resolve(filename));
            return filename;
        } catch (IOException e) {
            throw new RuntimeException("Échec du stockage du fichier.", e);
        }
    }

    private void deleteFile(String filename) {
        try {
            Files.deleteIfExists(rootLocation.resolve(filename));
        } catch (IOException e) {
            System.err.println("Échec de la suppression du fichier: " + filename);
        }
    }

}

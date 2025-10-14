package org.vps.product_management.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RestController;
import org.vps.product_management.entities.Product;
import org.vps.product_management.enums.Categorie;

import java.time.LocalDate;
import java.util.List;

@RestController
public interface ProductRepository extends JpaRepository<Product,Long> {
    List<Product> findByCategorieAndDateExpirationBefore(Categorie categorie, LocalDate date);
    Page<Product> findByNomContainingIgnoreCase(String keyword, Pageable pageable);
}

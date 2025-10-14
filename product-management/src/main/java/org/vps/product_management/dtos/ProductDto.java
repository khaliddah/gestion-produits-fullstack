package org.vps.product_management.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.vps.product_management.enums.Categorie;
import org.vps.product_management.validation.ValidProductByCategory;

import java.time.LocalDate;
import java.time.LocalDateTime;

@ValidProductByCategory
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductDto {

    private Long id;

    @NotBlank(message = "Le nom ne peut pas être vide.")
    private String nom;

    @NotNull(message = "Le prix est obligatoire.")
    @Positive(message = "Le prix doit être positif.")
    private Double prix;

    @NotNull(message = "La catégorie est obligatoire.")
    private Categorie categorie;

    private String reference;
    private String matricule;
    private LocalDate dateExpiration;

    private LocalDateTime creationDate;
    private String fichier;

}

package org.vps.product_management.mappers;

import org.springframework.stereotype.Component;
import org.vps.product_management.dtos.ProductDto;
import org.vps.product_management.entities.Product;

@Component
public class ProductMapper {

    public Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        return Product.builder()
                .nom(dto.getNom())
                .prix(dto.getPrix())
                .categorie(dto.getCategorie())
                .reference(dto.getReference())
                .matricule(dto.getMatricule())
                .dateExpiration(dto.getDateExpiration())
                .build();
    }

    public ProductDto toDto(Product entity) {
        if (entity == null) {
            return null;
        }
        ProductDto dto = new ProductDto();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrix(entity.getPrix());
        dto.setCategorie(entity.getCategorie());
        dto.setReference(entity.getReference());
        dto.setMatricule(entity.getMatricule());
        dto.setDateExpiration(entity.getDateExpiration());
        dto.setCreationDate(entity.getCreationDate());
        dto.setFichier(entity.getFichier());
        return dto;
    }

    public void updateEntityFromDto(ProductDto dto, Product entity) {
        entity.setNom(dto.getNom());
        entity.setPrix(dto.getPrix());
        entity.setCategorie(dto.getCategorie());
        entity.setReference(dto.getReference());
        entity.setMatricule(dto.getMatricule());
        entity.setDateExpiration(dto.getDateExpiration());
    }

}

package org.vps.product_management.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.vps.product_management.dtos.ProductDto;

public class ProductCategoryValidator implements ConstraintValidator<ValidProductByCategory, ProductDto> {

    @Override
    public boolean isValid(ProductDto dto, ConstraintValidatorContext context) {
        if (dto == null || dto.getCategorie() == null) {
            return true;
        }

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        switch (dto.getCategorie()) {
            case INFORMATIQUE:
                if (isBlank(dto.getReference())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("La référence est obligatoire pour la catégorie Informatique.")
                            .addPropertyNode("reference").addConstraintViolation();
                }

                if (!isBlank(dto.getMatricule())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'matricule' ne doit pas être renseigné pour la catégorie Informatique.")
                            .addPropertyNode("matricule").addConstraintViolation();
                }

                if (dto.getDateExpiration() != null) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'dateExpiration' ne doit pas être renseigné pour la catégorie Informatique.")
                            .addPropertyNode("dateExpiration").addConstraintViolation();
                }
                break;

            case VEHICULE:
                if (isBlank(dto.getMatricule())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le matricule est obligatoire pour la catégorie Véhicule.")
                            .addPropertyNode("matricule").addConstraintViolation();
                }

                if (!isBlank(dto.getReference())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'reference' ne doit pas être renseigné pour la catégorie Véhicule.")
                            .addPropertyNode("reference").addConstraintViolation();
                }

                if (dto.getDateExpiration() != null) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'dateExpiration' ne doit pas être renseigné pour la catégorie Véhicule.")
                            .addPropertyNode("dateExpiration").addConstraintViolation();
                }

                break;

            case ALIMENTAIRE:
                if (dto.getDateExpiration() == null) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("La date d'expiration est obligatoire pour la catégorie Alimentaire.")
                            .addPropertyNode("dateExpiration").addConstraintViolation();
                }

                if (!isBlank(dto.getReference())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'reference' ne doit pas être renseigné pour la catégorie Alimentaire.")
                            .addPropertyNode("reference").addConstraintViolation();
                }

                if (!isBlank(dto.getMatricule())) {
                    isValid = false;
                    context.buildConstraintViolationWithTemplate("Le champ 'matricule' ne doit pas être renseigné pour la catégorie Alimentaire.")
                            .addPropertyNode("matricule").addConstraintViolation();
                }

                break;
        }

        return isValid;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}

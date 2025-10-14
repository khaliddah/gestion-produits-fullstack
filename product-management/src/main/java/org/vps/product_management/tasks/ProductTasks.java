package org.vps.product_management.tasks;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.vps.product_management.entities.Product;
import org.vps.product_management.enums.Categorie;
import org.vps.product_management.repositories.ProductRepository;
import org.vps.product_management.services.EmailService;

import java.time.LocalDate;
import java.util.List;

@Component
@AllArgsConstructor
@Slf4j
public class ProductTasks {

    private final ProductRepository productRepository;
    private final EmailService emailService;

    // S'exécute tous les jours à 8h du matin
    @Scheduled(cron = "0 0 8 * * ?")
    public void archiveExpiredProducts() {
        log.info("Exécution de la tâche d'archivage des produits périmés...");
        List<Product> expiredProducts = productRepository
                .findByCategorieAndDateExpirationBefore(Categorie.ALIMENTAIRE, LocalDate.now());

        if (expiredProducts.isEmpty()) {
            log.info("Aucun produit alimentaire périmé trouvé.");
            return;
        }

        log.info("{} produits périmés trouvés. Suppression en cours...", expiredProducts.size());
        productRepository.deleteAll(expiredProducts);

        emailService.sendDailySummaryEmail(expiredProducts);
        log.info("Tâche d'archivage terminée.");
    }

}

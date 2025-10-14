package org.vps.product_management.services;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.vps.product_management.entities.Product;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendConfirmationEmail(Product product,String action) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@productapp.com");
            message.setTo("admin@productapp.com");
            message.setSubject("Produit " + action + ": " + product.getNom());
            message.setText("Le produit '" + product.getNom() + "' (ID: " + product.getId() + ") a été " + action + " avec succès.");
            mailSender.send(message);
            log.info("Email de confirmation envoyé pour le produit ID {}", product.getId());
        }catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de confirmation pour le produit ID {}: {}", product.getId(), e.getMessage());
        }
    }

    @Async
    public void sendDailySummaryEmail(List<Product> archivedProducts) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("khaliddahouari136@gmail.com");
            message.setTo("khaliddahouari136@gmail.com");
            message.setSubject("Rapport Quotidien des Produits");

            StringBuilder text = new StringBuilder("Rapport du jour :\n\n");
            text.append(archivedProducts.size()).append(" produit(s) alimentaire(s) périmé(s) ont été archivé(s) :\n");
            archivedProducts.forEach(p -> text.append("- ").append(p.getNom()).append(" (ID: ").append(p.getId()).append(")\n"));

            message.setText(text.toString());
            mailSender.send(message);
            log.info("Email de rapport quotidien envoyé.");
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi du rapport quotidien : {}", e.getMessage());
        }
    }
}

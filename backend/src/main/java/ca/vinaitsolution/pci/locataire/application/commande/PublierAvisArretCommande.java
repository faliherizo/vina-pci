package ca.vinaitsolution.pci.locataire.application.commande;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Publication d'un avis d'arrêt planifié depuis la console (ST-41), tel que saisi : période, message dans les deux langues, tous les
 * tenants ou ceux désignés (la liste est ignorée quand l'avis vise tous les tenants).
 */
public record PublierAvisArretCommande(Instant debut, Instant fin, String messageFr, String messageEn, boolean estTousLesLocataires,
                                       List<UUID> locataires) {
}

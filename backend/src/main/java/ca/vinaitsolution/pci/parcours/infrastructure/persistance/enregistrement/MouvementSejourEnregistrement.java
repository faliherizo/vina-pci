package ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement;

import java.time.LocalDateTime;
import java.util.UUID;

/** Mouvement d'un séjour lu en projection JPQL (ST-36 b) : rang dans l'historique, unité, début, nature, annulation éventuelle. */
public record MouvementSejourEnregistrement(UUID sejourId, int rang, UUID uniteId, LocalDateTime debut, String nature,
                                            LocalDateTime annuleLe) {
}

package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.time.Instant;
import java.util.Optional;

/** État d'une clé à un instant : une clé révoquée le reste, même après son échéance. */
public enum EtatCle {
    ACTIVE,
    EXPIREE,
    REVOQUEE;

    public static EtatCle de(Instant expireLe, Optional<Instant> revoqueeLe, Instant instant) {
        if (revoqueeLe.isPresent()) {
            return REVOQUEE;
        }
        return instant.isBefore(expireLe) ? ACTIVE : EXPIREE;
    }
}

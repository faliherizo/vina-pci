package ca.vinaitsolution.pci.extraction.application.vue;

import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;

import java.time.Instant;
import java.util.Optional;

/** Compte ODBC actif du tenant (ST-74) et son mode (ST-77) : jamais son mot de passe. */
public record CompteOdbcVue(String nom, String libelle, String creePar, Instant creeLe, Optional<Instant> renouveleLe,
                            ModeCompteOdbc mode) {
}

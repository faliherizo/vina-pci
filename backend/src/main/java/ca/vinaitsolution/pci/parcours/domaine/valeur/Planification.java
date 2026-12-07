package ca.vinaitsolution.pci.parcours.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Où et quand l'usager est attendu (ST-51) : début du rendez-vous, installation, et code de la clinique chez la source (AIL-3.1,
 * facultatif, au plus {@value #CLINIQUE_MAXIMALE} caractères). Deux planifications égales ne font pas une nouvelle version.
 */
public record Planification(LocalDateTime debut, InstallationRef installation, Optional<String> clinique) {

    public static final String CLINIQUE_INVALIDE = "parcours.rendez-vous.clinique-invalide";
    public static final int CLINIQUE_MAXIMALE = 20;

    public Planification {
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(clinique, "clinique");
        if (clinique.filter(code -> code.isBlank() || code.length() > CLINIQUE_MAXIMALE).isPresent()) {
            throw ValidationEchouee.surLeChamp("clinique", CLINIQUE_INVALIDE);
        }
    }
}

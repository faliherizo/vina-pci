package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Données du patient exigées par SI-SPIN (ST-07 c, A-15) : numéro de dossier, date de naissance, code du sexe. Lues au moment de
 * l'envoi, jamais stockées dans la boîte d'envoi ; aucune n'apparaît dans {@code toString}.
 */
public record PatientTransmis(String dossier, LocalDate dateNaissance, String sexe) {

    public PatientTransmis {
        Objects.requireNonNull(dossier, "dossier");
        Objects.requireNonNull(dateNaissance, "dateNaissance");
        Objects.requireNonNull(sexe, "sexe");
    }

    @Override
    public String toString() {
        return "PatientTransmis[***]";
    }
}

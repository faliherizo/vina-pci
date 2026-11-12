package ca.vinaitsolution.pci.analytique.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;

import java.util.Map;
import java.util.Objects;

/**
 * Indicateur du tenant (ST-08, règles 1 et 5) : code, libellés et formule ; chaque révision de la formule incrémente la version
 * affichée avec le résultat (CA-5). Aucune formule n'est figée dans le code (Q-01).
 */
public final class Indicateur {

    private final Identite identite;
    private final Map<String, String> libelles;
    private Formule formule;
    private Suivi suivi;

    public record Identite(IndicateurId id, LocataireId locataire, CodeIndicateur code) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(code, "code");
        }
    }

    /** Version de la formule et dernière signature (création ou révision). */
    public record Suivi(int version, Signature signature) {

        public Suivi {
            Objects.requireNonNull(signature, "signature");
        }
    }

    public Indicateur(Identite identite, Map<String, String> libelles, Formule formule, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.libelles = Map.copyOf(Objects.requireNonNull(libelles, "libelles"));
        this.formule = Objects.requireNonNull(formule, "formule");
        this.suivi = Objects.requireNonNull(suivi, "suivi");
    }

    public static Indicateur creer(Identite identite, Map<String, String> libelles, Formule formule, Signature signature) {
        return new Indicateur(identite, libelles, formule, new Suivi(1, signature));
    }

    /** Révise la formule (CA-5) : nouvelle version. */
    public void reviser(Formule nouvelle, Signature signature) {
        formule = Objects.requireNonNull(nouvelle, "nouvelle");
        suivi = new Suivi(suivi.version() + 1, signature);
    }

    public IndicateurId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public Identite identite() {
        return identite;
    }

    public Map<String, String> libelles() {
        return libelles;
    }

    public Formule formule() {
        return formule;
    }

    public Suivi suivi() {
        return suivi;
    }
}

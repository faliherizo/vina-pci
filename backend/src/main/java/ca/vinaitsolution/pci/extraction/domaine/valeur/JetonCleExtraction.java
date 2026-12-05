package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clé telle que la personne la colle dans Excel ou Power BI : {@code pci_ext_<tenant>_<clé>.<secret>}. Le tenant y figure pour que la
 * clé soit cherchée dans la portée de son tenant (RLS) ; il n'accorde rien à lui seul, le secret est vérifié.
 */
public record JetonCleExtraction(LocataireId locataire, CleExtractionId cle, SecretCle secret) {

    public static final String PREFIXE = "pci_ext_";
    private static final String UUID_TEXTE = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
    private static final Pattern FORME = Pattern.compile(PREFIXE + "(" + UUID_TEXTE + ")_(" + UUID_TEXTE + ")\\.([A-Za-z0-9_-]{32,128})");

    public JetonCleExtraction {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(cle, "cle");
        Objects.requireNonNull(secret, "secret");
    }

    /** Vide si le texte n'a pas la forme d'une clé. */
    public static Optional<JetonCleExtraction> lire(String texte) {
        Matcher forme = FORME.matcher(texte);
        if (!forme.matches()) {
            return Optional.empty();
        }
        return Optional.of(new JetonCleExtraction(new LocataireId(UUID.fromString(forme.group(1))),
                new CleExtractionId(UUID.fromString(forme.group(2))), new SecretCle(forme.group(3))));
    }

    public String texte() {
        return PREFIXE + locataire.valeur() + "_" + cle.valeur() + "." + secret.valeur();
    }

    @Override
    public String toString() {
        return "JetonCleExtraction[cle=" + cle.valeur() + ", ***]";
    }
}

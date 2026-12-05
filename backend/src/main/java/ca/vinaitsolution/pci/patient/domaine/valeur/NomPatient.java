package ca.vinaitsolution.pci.patient.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Nom et prénom du patient ; la forme normalisée (sans accents, majuscules) fonde l'empreinte de la recherche exacte (ADR 0040). */
public record NomPatient(String nom, String prenom) {

    static final int LONGUEUR_MAXIMALE = 100;
    static final String INVALIDE = "patient.nom.invalide";
    private static final Pattern DIACRITIQUES = Pattern.compile("\\p{M}");

    public NomPatient {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (estInvalide(nom)) {
            erreurs.add(new ErreurChamp("nom", INVALIDE));
        }
        if (estInvalide(prenom)) {
            erreurs.add(new ErreurChamp("prenom", INVALIDE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        nom = nom.strip();
        prenom = prenom.strip();
    }

    public String nomNormalise() {
        return normaliser(nom);
    }

    public static String normaliser(String texte) {
        String sansAccents = DIACRITIQUES.matcher(Normalizer.normalize(texte.strip(), Normalizer.Form.NFD))
                .replaceAll("");
        return sansAccents.toUpperCase(Locale.ROOT);
    }

    private static boolean estInvalide(String texte) {
        return texte == null || texte.isBlank() || texte.length() > LONGUEUR_MAXIMALE;
    }

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "NomPatient[***]";
    }
}

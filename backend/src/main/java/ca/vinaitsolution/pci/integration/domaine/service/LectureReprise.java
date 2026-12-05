package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;

import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Lecture commune aux natures de reprise du système maison (ST-47, ST-48, ADR 0050) : un fichier vide, trop volumineux
 * ({@value #CARACTERES_MAXIMUM} caractères, contrôlés avant toute analyse, ou {@value #MAXIMUM} lignes) ou sans une colonne décrite est
 * refusé ; chaque ligne est rendue avec son numéro (en-tête = 1) et les valeurs des colonnes désignées. L'interprétation des valeurs
 * (dates, levée, profondeur) revient à la lecture de chaque nature.
 */
public final class LectureReprise {

    public static final int MAXIMUM = 5_000;
    /** Environ 400 caractères par ligne pour 5 000 lignes : un fichier plus gros n'est pas même découpé. */
    public static final int CARACTERES_MAXIMUM = 2_000_000;
    /** Profondeur reprise (hypothèse Q-105) : une donnée levée avant est hors profondeur. */
    public static final Period PROFONDEUR = Period.ofYears(2);
    static final String VIDE = "integration.reprise.vide";
    static final String TROP_VOLUMINEUX = "integration.reprise.trop-volumineux";
    static final String VALEUR_MANQUANTE = "integration.reprise.valeur-manquante";
    static final String VALEUR_TROP_LONGUE = "integration.reprise.valeur-trop-longue";
    static final String LEVEE_INCOMPLETE = "integration.reprise.levee-incomplete";
    static final String FIN_ANTERIEURE = "integration.reprise.fin-anterieure";

    private LectureReprise() {
    }

    /** Lignes de données du fichier, selon la description ; refus du fichier entier sur ses bornes ou une colonne absente. */
    public static <C extends Enum<C> & ChampRepris> List<Ligne<C>> lire(String contenu, DescriptionReprise<C> description) {
        if (contenu.length() > CARACTERES_MAXIMUM) {
            throw ValidationEchouee.surLeChamp("contenu", TROP_VOLUMINEUX);
        }
        List<List<String>> lignes = LectureCsv.lire(contenu, description.separateur());
        if (lignes.size() < 2) {
            throw ValidationEchouee.surLeChamp("contenu", VIDE);
        }
        if (lignes.size() - 1 > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("contenu", TROP_VOLUMINEUX);
        }
        Map<C, Integer> positions = positions(lignes.getFirst(), description);
        return IntStream.range(1, lignes.size()).mapToObj(rang -> new Ligne<>(rang + 1, lignes.get(rang), positions)).toList();
    }

    /** Position de chaque colonne désignée dans l'en-tête ; une colonne désignée absente refuse le fichier. */
    private static <C extends Enum<C> & ChampRepris> Map<C, Integer> positions(List<String> entete, DescriptionReprise<C> description) {
        List<String> noms = entete.stream().map(String::strip).toList();
        Map<C, Integer> positions = new HashMap<>();
        for (C champ : description.donnees()) {
            description.colonne(champ).ifPresent(nom -> positions.put(champ, noms.indexOf(nom)));
        }
        if (positions.containsValue(-1)) {
            throw ValidationEchouee.surLeChamp("contenu", ConversionCsvAdt.COLONNE_ABSENTE);
        }
        return Map.copyOf(positions);
    }

    /**
     * Une ligne lue : numéro dans le fichier (en-tête = 1), valeurs, position des colonnes désignées. Son {@code toString()} ne montre
     * aucune valeur du fichier.
     *
     * @param <C> données de la nature reprise
     */
    public record Ligne<C extends Enum<C> & ChampRepris>(int numero, List<String> valeurs, Map<C, Integer> positions) {

        public Ligne {
            valeurs = List.copyOf(valeurs);
            Objects.requireNonNull(positions, "positions");
        }

        /** Valeur de cette donnée, sans les blancs qui l'entourent ; vide si la colonne n'est pas désignée ou la cellule vide. */
        public Optional<String> valeur(C champ) {
            return Optional.ofNullable(positions.get(champ)).filter(position -> position < valeurs.size())
                    .map(position -> valeurs.get(position).strip()).filter(valeur -> !valeur.isEmpty());
        }

        /** Premier défaut commun de la ligne : une donnée obligatoire vide, puis une valeur plus longue que sa donnée ne l'admet. */
        public Optional<String> defaut(List<C> donnees) {
            if (donnees.stream().anyMatch(champ -> champ.estRequis() && valeur(champ).isEmpty())) {
                return Optional.of(VALEUR_MANQUANTE);
            }
            if (donnees.stream().anyMatch(champ -> valeur(champ).filter(texte -> texte.length() > champ.longueurMaximale()).isPresent())) {
                return Optional.of(VALEUR_TROP_LONGUE);
            }
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "Ligne[numero=" + numero + ", valeurs=***]";
        }
    }
}

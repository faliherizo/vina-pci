package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.LignePortageRepris;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Lit un fichier de reprise des portages décrit par le pilote ou au gabarit (ST-47, ADR 0050). Une ligne est refusée pour son premier
 * défaut (valeur obligatoire vide, date illisible, levée incomplète, fin antérieure au début) ; un portage levé avant la profondeur
 * reprise (2 ans, hypothèse Q-105) est hors profondeur, une valeur plus longue que son champ ne l'admet est refusée. Un fichier vide,
 * trop volumineux ({@value #CARACTERES_MAXIMUM} caractères, contrôlés avant toute analyse, ou {@value #MAXIMUM} lignes) ou sans une
 * colonne décrite est refusé.
 */
public final class LecturePortagesRepris {

    public static final int MAXIMUM = 5_000;
    /** Environ 400 caractères par ligne pour 5 000 lignes : un fichier plus gros n'est pas même découpé. */
    public static final int CARACTERES_MAXIMUM = 2_000_000;
    public static final Period PROFONDEUR = Period.ofYears(2);
    static final String VIDE = "integration.reprise.vide";
    static final String TROP_VOLUMINEUX = "integration.reprise.trop-volumineux";
    static final String VALEUR_MANQUANTE = "integration.reprise.valeur-manquante";
    static final String LEVEE_INCOMPLETE = "integration.reprise.levee-incomplete";
    static final String FIN_ANTERIEURE = "integration.reprise.fin-anterieure";
    static final String VALEUR_TROP_LONGUE = "integration.reprise.valeur-trop-longue";

    private LecturePortagesRepris() {
    }

    public static List<LignePortageRepris> lire(String contenu, DescriptionReprise description, LocalDate aujourdhui) {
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
        Map<ChampPortageRepris, Integer> positions = positions(lignes.getFirst(), description);
        Lecteur lecteur = new Lecteur(description.formatDates(), aujourdhui.minus(PROFONDEUR));
        return IntStream.range(1, lignes.size()).mapToObj(rang -> lecteur.lire(new Ligne(rang + 1, lignes.get(rang), positions))).toList();
    }

    /** Position de chaque colonne désignée dans l'en-tête ; une colonne désignée absente refuse le fichier. */
    private static Map<ChampPortageRepris, Integer> positions(List<String> entete, DescriptionReprise description) {
        List<String> noms = entete.stream().map(String::strip).toList();
        Map<ChampPortageRepris, Integer> positions = new EnumMap<>(ChampPortageRepris.class);
        for (ChampPortageRepris champ : ChampPortageRepris.values()) {
            description.colonne(champ).ifPresent(nom -> positions.put(champ, noms.indexOf(nom)));
        }
        if (positions.containsValue(-1)) {
            throw ValidationEchouee.surLeChamp("contenu", ConversionCsvAdt.COLONNE_ABSENTE);
        }
        return positions;
    }

    /** Lecture d'une ligne selon le format des dates et la limite de profondeur. */
    private record Lecteur(DateTimeFormatter format, LocalDate limite) {

        LignePortageRepris lire(Ligne ligne) {
            if (Arrays.stream(ChampPortageRepris.values()).anyMatch(champ -> champ.estRequis() && ligne.valeur(champ).isEmpty())) {
                return new LignePortageRepris.Refusee(ligne.numero(), VALEUR_MANQUANTE);
            }
            if (Arrays.stream(ChampPortageRepris.values())
                    .anyMatch(champ -> ligne.valeur(champ).filter(valeur -> valeur.length() > champ.longueurMaximale()).isPresent())) {
                return new LignePortageRepris.Refusee(ligne.numero(), VALEUR_TROP_LONGUE);
            }
            Optional<LocalDate> debut = date(ligne.valeur(ChampPortageRepris.DEBUT));
            Optional<String> finLue = ligne.valeur(ChampPortageRepris.FIN);
            Optional<LocalDate> fin = finLue.flatMap(texte -> date(Optional.of(texte)));
            if (debut.isEmpty() || finLue.isPresent() && fin.isEmpty()) {
                return new LignePortageRepris.Refusee(ligne.numero(), ConversionCsvAdt.DATE_ILLISIBLE);
            }
            Optional<String> motif = ligne.valeur(ChampPortageRepris.MOTIF_FIN);
            if (fin.isPresent() != motif.isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), LEVEE_INCOMPLETE);
            }
            return levee(ligne, debut.get(), fin.map(jour -> new LignePortageRepris.Levee(jour, motif.orElseThrow())));
        }

        private LignePortageRepris levee(Ligne ligne, LocalDate debut, Optional<LignePortageRepris.Levee> levee) {
            if (levee.filter(fin -> fin.fin().isBefore(debut)).isPresent()) {
                return new LignePortageRepris.Refusee(ligne.numero(), FIN_ANTERIEURE);
            }
            if (levee.filter(fin -> fin.fin().isBefore(limite)).isPresent()) {
                return new LignePortageRepris.HorsProfondeur(ligne.numero());
            }
            return new LignePortageRepris.Lue(ligne.numero(), ligne.valeur(ChampPortageRepris.IDENTIFIANT).orElseThrow(),
                    ligne.valeur(ChampPortageRepris.AGENT).orElseThrow(), debut, levee);
        }

        private Optional<LocalDate> date(Optional<String> texte) {
            try {
                return texte.map(jour -> LocalDate.parse(jour, format));
            } catch (DateTimeException illisible) {
                return Optional.empty();
            }
        }
    }

    /** Une ligne lue : numéro dans le fichier (en-tête = 1), valeurs, position des colonnes désignées. */
    private record Ligne(int numero, List<String> valeurs, Map<ChampPortageRepris, Integer> positions) {

        Optional<String> valeur(ChampPortageRepris champ) {
            return Optional.ofNullable(positions.get(champ)).filter(position -> position < valeurs.size())
                    .map(position -> valeurs.get(position).strip()).filter(valeur -> !valeur.isEmpty());
        }
    }
}

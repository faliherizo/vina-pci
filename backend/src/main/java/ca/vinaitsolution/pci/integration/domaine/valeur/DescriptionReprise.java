package ca.vinaitsolution.pci.integration.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Description d'un fichier de reprise d'une nature (ST-47 à ST-50, ADR 0050) : données de la nature, séparateur, colonne de chaque
 * donnée et format des dates. Le gabarit publié de chaque nature en est une instance ; le pilote peut décrire son propre fichier,
 * sans programmation (ADR 0005).
 *
 * @param <C> données de la nature reprise
 */
public record DescriptionReprise<C extends Enum<C> & ChampRepris>(Class<C> champs, char separateur, Map<C, String> colonnes,
                                                                 String formatDate) {

    /** Gabarit publié des portages : virgule, colonnes nommées en minuscules, dates ISO. */
    public static final DescriptionReprise<ChampPortageRepris> GABARIT_PORTAGES = new DescriptionReprise<>(ChampPortageRepris.class, ',',
            Map.of(ChampPortageRepris.IDENTIFIANT, "identifiant", ChampPortageRepris.AGENT, "agent", ChampPortageRepris.DEBUT, "debut",
                    ChampPortageRepris.FIN, "fin", ChampPortageRepris.MOTIF_FIN, "motif_fin"), "yyyy-MM-dd");
    /** Gabarit publié des précautions (ST-48) : virgule, colonnes nommées en minuscules, dates ISO avec l'heure et la minute. */
    public static final DescriptionReprise<ChampPrecautionReprise> GABARIT_PRECAUTIONS = new DescriptionReprise<>(
            ChampPrecautionReprise.class, ',', Map.of(ChampPrecautionReprise.IDENTIFIANT, "identifiant",
            ChampPrecautionReprise.INSTALLATION, "installation", ChampPrecautionReprise.TYPE, "type", ChampPrecautionReprise.MOTIF,
            "motif", ChampPrecautionReprise.DEBUT, "debut", ChampPrecautionReprise.FIN, "fin", ChampPrecautionReprise.MOTIF_LEVEE,
            "motif_levee"), "yyyy-MM-dd HH:mm");
    /** Gabarit publié des cas de surveillance (ST-49) : virgule, colonnes nommées en minuscules, dates ISO sans heure. */
    public static final DescriptionReprise<ChampCasRepris> GABARIT_CAS = new DescriptionReprise<>(ChampCasRepris.class, ',',
            Map.of(ChampCasRepris.IDENTIFIANT, "identifiant", ChampCasRepris.INSTALLATION, "installation", ChampCasRepris.PROGRAMME,
                    "programme", ChampCasRepris.ETAT, "etat", ChampCasRepris.DEBUT, "debut"), "yyyy-MM-dd");
    /** Gabarit publié des éclosions (ST-50) : virgule, colonnes nommées en minuscules, dates ISO sans heure. */
    public static final DescriptionReprise<ChampEclosionReprise> GABARIT_ECLOSIONS = new DescriptionReprise<>(ChampEclosionReprise.class,
            ',', Map.of(ChampEclosionReprise.NUMERO, "numero", ChampEclosionReprise.INSTALLATIONS, "installations",
            ChampEclosionReprise.CATEGORIE, "categorie", ChampEclosionReprise.AGENT, "agent", ChampEclosionReprise.MESURES, "mesures",
            ChampEclosionReprise.DEBUT, "debut", ChampEclosionReprise.CLOTURE, "cloture"), "yyyy-MM-dd");
    static final String COLONNE_REQUISE = "integration.reprise.colonne-requise";

    public DescriptionReprise {
        Objects.requireNonNull(champs, "champs");
        Map<C, String> designees = Map.copyOf(colonnes);
        colonnes = designees;
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (!DescriptionCsv.SEPARATEURS.contains(separateur)) {
            erreurs.add(new ErreurChamp("description.separateur", DescriptionCsv.SEPARATEUR_INVALIDE));
        }
        if (Arrays.stream(champs.getEnumConstants()).anyMatch(champ -> champ.estRequis() && nom(designees, champ).isEmpty())) {
            erreurs.add(new ErreurChamp("description.colonnes", COLONNE_REQUISE));
        }
        if (!estUnFormat(formatDate)) {
            erreurs.add(new ErreurChamp("description.formatDate", DescriptionCsv.FORMAT_INVALIDE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Même nature, autre séparateur, autres colonnes, autre format : la description saisie par le pilote. */
    public DescriptionReprise<C> decrite(char autreSeparateur, Map<C, String> autresColonnes, String autreFormat) {
        return new DescriptionReprise<>(champs, autreSeparateur, autresColonnes, autreFormat);
    }

    /** Données de la nature, dans l'ordre du gabarit. */
    public List<C> donnees() {
        return List.of(champs.getEnumConstants());
    }

    /** Colonne qui porte cette donnée, si le pilote l'a désignée. */
    public Optional<String> colonne(C champ) {
        return nom(colonnes, champ);
    }

    public DateTimeFormatter formatDates() {
        return DateTimeFormatter.ofPattern(formatDate);
    }

    /** En-tête du fichier au gabarit : colonnes désignées, dans l'ordre des données. */
    public String entete() {
        return String.join(String.valueOf(separateur), donnees().stream().map(this::colonne).flatMap(Optional::stream).toList());
    }

    private static <C> Optional<String> nom(Map<C, String> colonnes, C champ) {
        return Optional.ofNullable(colonnes.get(champ)).map(String::strip).filter(nom -> !nom.isEmpty());
    }

    private static boolean estUnFormat(String motif) {
        if (motif == null || motif.isBlank()) {
            return false;
        }
        try {
            DateTimeFormatter.ofPattern(motif);
            return true;
        } catch (IllegalArgumentException invalide) {
            return false;
        }
    }
}

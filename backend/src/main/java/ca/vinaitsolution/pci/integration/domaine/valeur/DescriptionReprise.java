package ca.vinaitsolution.pci.integration.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Description d'un fichier de reprise des portages (ST-47, ADR 0050) : séparateur, colonne de chaque donnée et format des dates. Le
 * gabarit publié avec la solution en est une instance ; le pilote peut décrire son propre fichier, sans programmation (ADR 0005).
 */
public record DescriptionReprise(char separateur, Map<ChampPortageRepris, String> colonnes, String formatDate) {

    /** Gabarit publié des portages : virgule, colonnes nommées en minuscules, dates ISO. */
    public static final DescriptionReprise GABARIT_PORTAGES = new DescriptionReprise(',', Map.of(ChampPortageRepris.IDENTIFIANT,
            "identifiant", ChampPortageRepris.AGENT, "agent", ChampPortageRepris.DEBUT, "debut", ChampPortageRepris.FIN, "fin",
            ChampPortageRepris.MOTIF_FIN, "motif_fin"), "yyyy-MM-dd");
    static final String COLONNE_REQUISE = "integration.reprise.colonne-requise";

    public DescriptionReprise {
        Map<ChampPortageRepris, String> designees = Map.copyOf(colonnes);
        colonnes = designees;
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (!DescriptionCsv.SEPARATEURS.contains(separateur)) {
            erreurs.add(new ErreurChamp("description.separateur", DescriptionCsv.SEPARATEUR_INVALIDE));
        }
        if (Arrays.stream(ChampPortageRepris.values()).anyMatch(champ -> champ.estRequis() && nom(designees, champ).isEmpty())) {
            erreurs.add(new ErreurChamp("description.colonnes", COLONNE_REQUISE));
        }
        if (!estUnFormat(formatDate)) {
            erreurs.add(new ErreurChamp("description.formatDate", DescriptionCsv.FORMAT_INVALIDE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Colonne qui porte cette donnée, si le pilote l'a désignée. */
    public Optional<String> colonne(ChampPortageRepris champ) {
        return nom(colonnes, champ);
    }

    public DateTimeFormatter formatDates() {
        return DateTimeFormatter.ofPattern(formatDate);
    }

    /** En-tête du fichier au gabarit : colonnes désignées, dans l'ordre des données. */
    public String entete() {
        return String.join(String.valueOf(separateur), Arrays.stream(ChampPortageRepris.values()).map(this::colonne)
                .flatMap(Optional::stream).toList());
    }

    private static Optional<String> nom(Map<ChampPortageRepris, String> colonnes, ChampPortageRepris champ) {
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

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
import java.util.Set;

/**
 * Description d'un CSV d'admissions par le tenant (ST-29, ADR 0023 révisé) : séparateur, colonne de chaque champ, valeur du fichier
 * pour chaque événement HL7 (sans valeur décrite : le code HL7 lui-même), formats du moment et de la naissance. Aucune colonne n'est
 * figée dans le code (ADR 0005).
 */
public record DescriptionCsv(char separateur, Map<ChampCsv, String> colonnes, Map<String, String> evenements, Formats formats) {

    public static final Set<Character> SEPARATEURS = Set.of(',', ';', '\t', '|');
    /** Événements ADT que la réception sait appliquer (ST-01, ST-16 a). */
    public static final Set<String> EVENEMENTS_HL7 = Set.of("A01", "A02", "A03", "A08", "A12", "A13");
    static final String SEPARATEUR_INVALIDE = "integration.csv.separateur-invalide";
    static final String COLONNE_REQUISE = "integration.csv.colonne-requise";
    static final String FORMAT_INVALIDE = "integration.csv.format-invalide";
    static final String EVENEMENT_INVALIDE = "integration.csv.evenement-invalide";

    /** Formats du moment (à la minute au moins) et de la date de naissance, au sens de {@link DateTimeFormatter}. */
    public record Formats(String moment, String naissance) {
    }

    public DescriptionCsv {
        Objects.requireNonNull(formats, "formats");
        Map<ChampCsv, String> designees = Map.copyOf(colonnes);
        colonnes = designees;
        evenements = Map.copyOf(evenements);
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (!SEPARATEURS.contains(separateur)) {
            erreurs.add(new ErreurChamp("description.separateur", SEPARATEUR_INVALIDE));
        }
        if (Arrays.stream(ChampCsv.values()).anyMatch(champ -> champ.estRequis() && nom(designees, champ).isEmpty())) {
            erreurs.add(new ErreurChamp("description.colonnes", COLONNE_REQUISE));
        }
        if (!evenements.keySet().stream().allMatch(EVENEMENTS_HL7::contains)) {
            erreurs.add(new ErreurChamp("description.evenements", EVENEMENT_INVALIDE));
        }
        valider(formats.moment(), "description.formatMoment", erreurs);
        valider(formats.naissance(), "description.formatNaissance", erreurs);
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Colonne qui porte ce champ, si le tenant l'a désignée. */
    public Optional<String> colonne(ChampCsv champ) {
        return nom(colonnes, champ);
    }

    /** Événement HL7 d'une valeur du fichier : la valeur décrite pour un événement, ou le code HL7 lui-même. */
    public Optional<String> evenement(String valeur) {
        return evenements.entrySet().stream().filter(entree -> entree.getValue().equals(valeur)).map(Map.Entry::getKey).findFirst()
                .or(() -> Optional.of(valeur).filter(EVENEMENTS_HL7::contains));
    }

    public DateTimeFormatter formatMoment() {
        return DateTimeFormatter.ofPattern(formats.moment());
    }

    public DateTimeFormatter formatNaissance() {
        return DateTimeFormatter.ofPattern(formats.naissance());
    }

    private static Optional<String> nom(Map<ChampCsv, String> colonnes, ChampCsv champ) {
        return Optional.ofNullable(colonnes.get(champ)).map(String::strip).filter(nom -> !nom.isEmpty());
    }

    private static void valider(String motif, String champ, List<ErreurChamp> erreurs) {
        if (motif == null || motif.isBlank() || !estUnFormat(motif)) {
            erreurs.add(new ErreurChamp(champ, FORMAT_INVALIDE));
        }
    }

    private static boolean estUnFormat(String motif) {
        try {
            DateTimeFormatter.ofPattern(motif);
            return true;
        } catch (IllegalArgumentException invalide) {
            return false;
        }
    }
}

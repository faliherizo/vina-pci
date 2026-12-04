package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.LigneLot;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageLot;

import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Convertit un CSV d'admissions décrit par le tenant en messages ADT HL7 (ST-29, ADR 0023 révisé) : une ligne par mouvement, rejouée
 * ensuite par la réception courante. Une ligne fautive est rejetée avec son motif ; son identifiant de contrôle est la colonne désignée
 * ou une empreinte stable de la ligne (un même fichier rechargé ne produit que des doublons).
 */
public final class ConversionCsvAdt {

    static final String COLONNE_ABSENTE = "integration.csv.colonne-absente";
    static final String VALEUR_MANQUANTE = "integration.csv.valeur-manquante";
    static final String CARACTERE_INTERDIT = "integration.csv.caractere-interdit";
    static final String EVENEMENT_INCONNU = "integration.csv.evenement-inconnu";
    static final String DATE_ILLISIBLE = "integration.csv.date-illisible";
    static final String CONTROLE_TROP_LONG = "integration.csv.controle-trop-long";
    private static final int LONGUEUR_CONTROLE = 50;
    private static final String SEPARATEURS_HL7 = "|^~\\&";
    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.BASIC_ISO_DATE;
    private static final int CHAMPS_PV1 = 20;
    private static final int PV1_UNITE = 3;
    private static final int PV1_TYPE_ADMISSION = 4;
    private static final int PV1_VISITE = 19;

    private ConversionCsvAdt() {
    }

    public static List<LigneLot> convertir(String contenu, DescriptionCsv description) {
        List<List<String>> lignes = LectureCsv.lire(contenu, description.separateur());
        if (lignes.size() < 2) {
            throw ValidationEchouee.surLeChamp("contenu", DecoupageLotHl7.VIDE);
        }
        if (lignes.size() - 1 > DecoupageLotHl7.MAXIMUM) {
            throw ValidationEchouee.surLeChamp("contenu", DecoupageLotHl7.TROP_VOLUMINEUX);
        }
        Map<ChampCsv, Integer> positions = positions(lignes.getFirst(), description);
        return IntStream.range(1, lignes.size())
                .mapToObj(rang -> convertir(new Ligne(rang + 1, lignes.get(rang), positions), description)).toList();
    }

    /** Position de chaque colonne désignée dans l'en-tête ; une colonne désignée absente refuse le fichier. */
    private static Map<ChampCsv, Integer> positions(List<String> entete, DescriptionCsv description) {
        List<String> noms = entete.stream().map(String::strip).toList();
        Map<ChampCsv, Integer> positions = new EnumMap<>(ChampCsv.class);
        for (ChampCsv champ : ChampCsv.values()) {
            description.colonne(champ).ifPresent(nom -> positions.put(champ, noms.indexOf(nom)));
        }
        if (positions.containsValue(-1)) {
            throw ValidationEchouee.surLeChamp("contenu", COLONNE_ABSENTE);
        }
        return positions;
    }

    private static LigneLot convertir(Ligne ligne, DescriptionCsv description) {
        Optional<String> motif = motif(ligne, description);
        if (motif.isPresent()) {
            return new LigneLot.Refusee("ligne-" + ligne.numero(), motif.get());
        }
        String controle = ligne.valeur(ChampCsv.CONTROLE).orElseGet(ligne::empreinte);
        return new LigneLot.Convertie(new MessageLot(message(ligne, description, controle), controle));
    }

    /** Premier défaut de la ligne : valeur obligatoire vide, séparateur HL7, événement non décrit, date illisible, contrôle trop long. */
    private static Optional<String> motif(Ligne ligne, DescriptionCsv description) {
        if (Arrays.stream(ChampCsv.values()).anyMatch(champ -> champ.estRequis() && ligne.valeur(champ).isEmpty())) {
            return Optional.of(VALEUR_MANQUANTE);
        }
        if (ligne.valeurs().stream().anyMatch(valeur -> valeur.chars().anyMatch(caractere -> SEPARATEURS_HL7.indexOf(caractere) >= 0))) {
            return Optional.of(CARACTERE_INTERDIT);
        }
        if (ligne.valeur(ChampCsv.EVENEMENT).flatMap(description::evenement).isEmpty()) {
            return Optional.of(EVENEMENT_INCONNU);
        }
        if (!estLisible(ligne, description)) {
            return Optional.of(DATE_ILLISIBLE);
        }
        return ligne.valeur(ChampCsv.CONTROLE).filter(controle -> controle.length() > LONGUEUR_CONTROLE).map(trop -> CONTROLE_TROP_LONG);
    }

    private static boolean estLisible(Ligne ligne, DescriptionCsv description) {
        try {
            LocalDateTime.parse(ligne.valeur(ChampCsv.MOMENT).orElseThrow(), description.formatMoment());
            ligne.valeur(ChampCsv.NAISSANCE).ifPresent(naissance -> LocalDate.parse(naissance, description.formatNaissance()));
            return true;
        } catch (DateTimeException illisible) {
            return false;
        }
    }

    private static String message(Ligne ligne, DescriptionCsv description, String controle) {
        String evenement = ligne.valeur(ChampCsv.EVENEMENT).flatMap(description::evenement).orElseThrow();
        String moment = MINUTE.format(LocalDateTime.parse(ligne.valeur(ChampCsv.MOMENT).orElseThrow(), description.formatMoment()));
        String naissance = ligne.valeur(ChampCsv.NAISSANCE).map(jour -> JOUR.format(LocalDate.parse(jour, description.formatNaissance())))
                .orElse("");
        String identifiants = ligne.valeur(ChampCsv.DOSSIER).orElseThrow() + "^^^^MR"
                + ligne.valeur(ChampCsv.NAM).map(nam -> "~" + nam + "^^^^JHN").orElse("");
        return String.join("\r",
                "MSH|^~\\&|CSV|PCI|PCI|PCI|" + moment + "||ADT^" + evenement + "|" + controle + "|P|2.5",
                "EVN|" + evenement + "|" + moment,
                "PID|1||" + identifiants + "||" + ligne.valeur(ChampCsv.NOM).orElse("") + "^" + ligne.valeur(ChampCsv.PRENOM).orElse("")
                        + "||" + naissance + "|" + ligne.valeur(ChampCsv.SEXE).orElse(""),
                pv1(ligne)) + "\r";
    }

    private static String pv1(Ligne ligne) {
        String[] champs = new String[CHAMPS_PV1];
        Arrays.fill(champs, "");
        champs[0] = "PV1";
        champs[1] = "1";
        champs[PV1_UNITE] = ligne.valeur(ChampCsv.UNITE).orElse("");
        champs[PV1_TYPE_ADMISSION] = ligne.valeur(ChampCsv.TYPE_ADMISSION).orElse("");
        champs[PV1_VISITE] = ligne.valeur(ChampCsv.VISITE).orElseThrow();
        return String.join("|", champs);
    }

    /** Une ligne lue : numéro dans le fichier (en-tête = 1), valeurs, position des colonnes désignées. */
    private record Ligne(int numero, List<String> valeurs, Map<ChampCsv, Integer> positions) {

        /** Valeur non vide du champ, si sa colonne est désignée et présente sur la ligne. */
        Optional<String> valeur(ChampCsv champ) {
            return Optional.ofNullable(positions.get(champ)).filter(position -> position < valeurs.size())
                    .map(position -> valeurs.get(position).strip()).filter(valeur -> !valeur.isEmpty());
        }

        String empreinte() {
            return "CSV-" + UUID.nameUUIDFromBytes(String.join("\u001F", valeurs).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
        }
    }
}

package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.PatientTransmis;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.champ;
import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.composantes;
import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.premiere;

/**
 * Analyse des sous-ensembles ADT (ST-01) et ORU (ST-01 bis) de HL7 v2, sans bibliothèque tierce (ADR de ST-01 et ST-01 bis).
 * Un message sans MSH-9 ADT ou ORU, sans MSH-10 ou sans PID est illisible ; un ADT exige aussi PV1-19.
 */
public final class AnalyseurHl7 {

    public static final String ILLISIBLE = "integration.message.illisible";
    static final int LONGUEUR_CONTROLE = 50;
    static final int LONGUEUR_EVENEMENT = 10;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter MINUTE = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private AnalyseurHl7() {
    }

    /** En-tête commun : type (MSH-9.1), événement (MSH-9.2), contrôle (MSH-10). */
    record Entete(String type, String evenement, String controle) {
    }

    public static MessageHl7 analyser(String brut) {
        SegmentsHl7 segments = SegmentsHl7.decouper(brut);
        Entete entete = entete(segments.exiger("MSH"));
        return switch (entete.type()) {
            case "ADT" -> adt(entete, segments);
            case "ORU" -> AnalyseurOru.analyser(entete, segments);
            default -> throw illisible();
        };
    }

    private static Entete entete(String[] msh) {
        String[] type = composantes(champ(msh, 8));
        String controle = champ(msh, 9);
        if (type.length < 2 || type[1].isEmpty() || type[1].length() > LONGUEUR_EVENEMENT || controle.isEmpty()
                || controle.length() > LONGUEUR_CONTROLE) {
            throw illisible();
        }
        return new Entete(type[0], type[1], controle);
    }

    private static MessageAdt adt(Entete entete, SegmentsHl7 segments) {
        String[] pid = segments.exiger("PID");
        String[] pv1 = segments.exiger("PV1");
        String numero = premiere(pv1, 19);
        if (numero.isEmpty()) {
            throw illisible();
        }
        LocalDateTime moment = moment(entete.evenement(), pv1, segments.premier("EVN"));
        String unite = premiere(pv1, 3);
        return new MessageAdt(entete.evenement(), entete.controle(), patient(pid),
                new MessageAdt.Visite(numero, unite.isEmpty() ? Optional.empty() : Optional.of(unite), moment));
    }

    static PatientTransmis patient(String[] pid) {
        String[] nom = composantes(champ(pid, 5));
        List<PatientTransmis.Identifiant> identifiants = Arrays.stream(champ(pid, 3).split("~"))
                .map(SegmentsHl7::composantes).filter(identifiant -> !identifiant[0].isEmpty())
                .map(identifiant -> new PatientTransmis.Identifiant(identifiant[0],
                        identifiant.length > 4 ? identifiant[4] : ""))
                .toList();
        return new PatientTransmis(nom[0], nom.length > 1 ? nom[1] : "", naissance(champ(pid, 7)), identifiants);
    }

    /** PID-7 : facultative ; présente mais malformée, le message est illisible (jamais de date devinée). */
    private static Optional<LocalDate> naissance(String champ) {
        if (champ.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(champ.substring(0, Math.min(champ.length(), 8)), JOUR));
        } catch (DateTimeParseException exception) {
            throw illisible();
        }
    }

    /** Admission : PV1-44 ; sortie : PV1-45 ; à défaut (et pour les autres événements), EVN-2. */
    private static LocalDateTime moment(String evenement, String[] pv1, Optional<String[]> evn) {
        String propre = switch (evenement) {
            case "A01" -> champ(pv1, 44);
            case "A03" -> champ(pv1, 45);
            default -> "";
        };
        return horodatage(propre.isEmpty() ? evn.map(segment -> champ(segment, 2)).orElse("") : propre);
    }

    /** Horodatage HL7 à la minute au moins (AAAAMMJJHHMM…) ; absent ou malformé, le message est illisible. */
    static LocalDateTime horodatage(String valeur) {
        if (valeur.length() < 12) {
            throw illisible();
        }
        try {
            return LocalDateTime.parse(valeur.substring(0, 12), MINUTE);
        } catch (DateTimeParseException exception) {
            throw illisible();
        }
    }

    static ValidationEchouee illisible() {
        return ValidationEchouee.surLeChamp("message", ILLISIBLE);
    }
}

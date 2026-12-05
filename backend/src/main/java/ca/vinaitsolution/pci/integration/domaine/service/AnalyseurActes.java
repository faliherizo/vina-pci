package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.MessageActes;

import java.util.List;
import java.util.Optional;

import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.champ;
import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.premiere;

/**
 * Analyse d'un message d'actes (ST-46, {@code BAR^P12}) : PID, PV1 facultatif (établissement PV1-3.4), puis un acte par PR1 — code
 * (PR1-3.1, 1 à {@value #CODE_MAXIMAL} caractères), moment (PR1-5, à la minute) et chirurgien (PR1-11.1, au plus
 * {@value #CHIRURGIEN_MAXIMAL} caractères). Un acte incomplet rend tout le message illisible : rien n'est deviné.
 */
final class AnalyseurActes {

    static final int ACTES_MAXIMAUX = 50;
    static final int CODE_MAXIMAL = 20;
    static final int CHIRURGIEN_MAXIMAL = 40;
    private static final int PR1_CODE = 3;
    private static final int PR1_MOMENT = 5;
    private static final int PR1_CHIRURGIEN = 11;

    private AnalyseurActes() {
    }

    static MessageActes analyser(AnalyseurHl7.Entete entete, SegmentsHl7 segments) {
        String[] pid = segments.exiger("PID");
        List<String[]> pr1 = segments.tous().stream().filter(segment -> "PR1".equals(segment[0])).toList();
        if (pr1.isEmpty() || pr1.size() > ACTES_MAXIMAUX) {
            throw AnalyseurHl7.illisible();
        }
        return new MessageActes(entete.evenement(), entete.controle(), AnalyseurHl7.patient(pid),
                segments.premier("PV1").flatMap(SegmentsHl7::etablissement), pr1.stream().map(AnalyseurActes::acte).toList());
    }

    private static MessageActes.Acte acte(String[] pr1) {
        String code = premiere(pr1, PR1_CODE).strip();
        String chirurgien = premiere(pr1, PR1_CHIRURGIEN).strip();
        if (code.isEmpty() || code.length() > CODE_MAXIMAL || chirurgien.length() > CHIRURGIEN_MAXIMAL) {
            throw AnalyseurHl7.illisible();
        }
        return new MessageActes.Acte(code, AnalyseurHl7.horodatage(champ(pr1, PR1_MOMENT)),
                Optional.of(chirurgien).filter(texte -> !texte.isEmpty()));
    }
}

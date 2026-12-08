package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.MessageHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageRendezVous;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageSansEffet;

import java.util.Optional;

import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.champ;
import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.composantes;
import static ca.vinaitsolution.pci.integration.domaine.service.SegmentsHl7.premiere;

/**
 * Analyse d'un message de rendez-vous (ST-51, {@code SIU}, hypothèse de Q-116 : HL7 2.5) : PID, puis SCH — identifiant chez la
 * source (SCH-2.1, à défaut SCH-1.1, au plus {@value #IDENTIFIANT_MAXIMAL} caractères) et début (SCH-11.4, à défaut AIS-4) —, puis
 * le lieu du premier AIL (AIL-3.1 clinique, au plus {@value #CLINIQUE_MAXIMALE} caractères ; AIL-3.4 établissement). L'absence
 * ({@code S26}) n'est pas analysée : elle est sans effet. Rien n'est deviné : un champ requis absent rend le message illisible.
 */
final class AnalyseurRendezVous {

    static final String ABSENCE = "S26";
    static final int IDENTIFIANT_MAXIMAL = 50;
    static final int CLINIQUE_MAXIMALE = 20;
    private static final int SCH_PLACER = 1;
    private static final int SCH_FILLER = 2;
    private static final int SCH_MOMENT = 11;
    private static final int TQ_DEBUT = 3;
    private static final int AIS_DEBUT = 4;
    private static final int AIL_LIEU = 3;

    private AnalyseurRendezVous() {
    }

    static MessageHl7 analyser(AnalyseurHl7.Entete entete, SegmentsHl7 segments) {
        if (ABSENCE.equals(entete.evenement())) {
            return new MessageSansEffet(entete.evenement(), entete.controle());
        }
        String[] pid = segments.exiger("PID");
        String[] sch = segments.exiger("SCH");
        Optional<String[]> ail = segments.premier("AIL");
        return new MessageRendezVous(entete.evenement(), entete.controle(), AnalyseurHl7.patient(pid),
                new MessageRendezVous.RendezVousTransmis(identifiant(sch), AnalyseurHl7.horodatage(debut(sch, segments)),
                        ail.flatMap(AnalyseurRendezVous::clinique), ail.flatMap(SegmentsHl7::etablissement)));
    }

    private static String identifiant(String[] sch) {
        String filler = premiere(sch, SCH_FILLER).strip();
        String identifiant = filler.isEmpty() ? premiere(sch, SCH_PLACER).strip() : filler;
        if (identifiant.isEmpty() || identifiant.length() > IDENTIFIANT_MAXIMAL) {
            throw AnalyseurHl7.illisible();
        }
        return identifiant;
    }

    private static String debut(String[] sch, SegmentsHl7 segments) {
        String[] tq = composantes(champ(sch, SCH_MOMENT));
        String propre = tq.length > TQ_DEBUT ? tq[TQ_DEBUT].strip() : "";
        return propre.isEmpty() ? segments.premier("AIS").map(ais -> premiere(ais, AIS_DEBUT).strip()).orElse("") : propre;
    }

    private static Optional<String> clinique(String[] ail) {
        String clinique = premiere(ail, AIL_LIEU).strip();
        if (clinique.length() > CLINIQUE_MAXIMALE) {
            throw AnalyseurHl7.illisible();
        }
        return Optional.of(clinique).filter(code -> !code.isEmpty());
    }
}

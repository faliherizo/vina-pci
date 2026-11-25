package ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.critere.CriteresMortalite;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.requete.RapporterMortaliteRequete;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.LigneMortaliteVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.RapportMortaliteVue;
import ca.vinaitsolution.pci.mortalite.domaine.service.LienInfection;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Diagnostic;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Rapport de mortalité (ST-22, A.4.6, A.4.8) : décès actifs de la période dans la portée, croisés avec les cas des 30 jours (port
 * publié de surveillance) et, pour la page, avec le statut de porteur (port publié d'alerte). Une installation demandée hors de la
 * portée ne rend aucun rapport (404).
 */
public class RapporterMortaliteGestionnaire {

    public static final int DECES_MAXIMAUX = 5000;
    public static final int CAS_MAXIMAUX = 50_000;
    static final int JOURS_MAXIMAUX = 366;
    static final String DEBUT_REQUIS = "mortalite.rapport.debut-requis";
    static final String FIN_REQUISE = "mortalite.rapport.fin-requise";
    static final String PERIODE_INVALIDE = "mortalite.rapport.periode-invalide";
    static final String PERIODE_TROP_LONGUE = "mortalite.rapport.periode-trop-longue";
    static final String TROP_DE_DECES = "mortalite.rapport.trop-de-deces";

    private final RegistreDeces registre;
    private final DiagnosticsPatients diagnostics;
    private final StatutPorteur statut;
    private final PorteeUtilisateur portee;

    /** Décès évalué : ses diagnostics des 30 jours et son association à une infection nosocomiale. */
    private static final class Evalue {
        private final DecesVue deces;
        private final List<Diagnostic> diagnostics;
        private final boolean estAssocie;

        private Evalue(DecesVue deces, List<Diagnostic> cas) {
            this.deces = deces;
            this.diagnostics = LienInfection.diagnostics(deces.constat().date(), cas);
            this.estAssocie = LienInfection.estAssocie(deces.constat().date(), cas);
        }
    }

    /** Ports publiés des modules surveillance (cas) et alerte (statut de porteur), et portée de l'utilisateur. */
    public RapporterMortaliteGestionnaire(RegistreDeces registre, DiagnosticsPatients diagnostics, StatutPorteur statut,
                                          PorteeUtilisateur portee) {
        this.registre = registre;
        this.diagnostics = diagnostics;
        this.statut = statut;
        this.portee = portee;
    }

    public Optional<RapportMortaliteVue> traiter(RapporterMortaliteRequete requete) {
        CriteresMortalite criteres = requete.criteres();
        PeriodeDecesVue periode = periode(criteres);
        Optional<Set<UUID>> autorisees = portee.installationsAutorisees(PermissionMortalite.LIRE.code());
        if (criteres.installation().isPresent() && autorisees.filter(set -> !set.contains(criteres.installation().get())).isPresent()) {
            return Optional.empty();
        }
        PeriodeDecesVue filtre = new PeriodeDecesVue(periode.debut(), periode.fin(), criteres.installation().map(Set::of).or(() -> autorisees));
        List<DecesVue> deces = registre.periode(requete.locataire(), filtre, DECES_MAXIMAUX + 1);
        if (deces.size() > DECES_MAXIMAUX) {
            throw ValidationEchouee.surLeChamp("fin", TROP_DE_DECES);
        }
        List<Evalue> evalues = evaluer(requete.locataire(), deces, periode);
        return Optional.of(new RapportMortaliteVue(totaux(evalues), page(requete.locataire(), evalues, criteres.pagination())));
    }

    private static PeriodeDecesVue periode(CriteresMortalite criteres) {
        LocalDate debut = criteres.debut().orElseThrow(() -> ValidationEchouee.surLeChamp("debut", DEBUT_REQUIS));
        LocalDate fin = criteres.fin().orElseThrow(() -> ValidationEchouee.surLeChamp("fin", FIN_REQUISE));
        if (fin.isBefore(debut)) {
            throw ValidationEchouee.surLeChamp("fin", PERIODE_INVALIDE);
        }
        if (ChronoUnit.DAYS.between(debut, fin) >= JOURS_MAXIMAUX) {
            throw ValidationEchouee.surLeChamp("fin", PERIODE_TROP_LONGUE);
        }
        return new PeriodeDecesVue(debut, fin, Optional.empty());
    }

    private List<Evalue> evaluer(LocataireId locataire, List<DecesVue> deces, PeriodeDecesVue periode) {
        Set<UUID> patients = deces.stream().map(DecesVue::patientId).collect(Collectors.toSet());
        Map<UUID, List<Diagnostic>> parPatient = diagnostics.cas(locataire, patients,
                        new DiagnosticsPatients.Periode(LienInfection.debutFenetre(periode.debut()), periode.fin()), CAS_MAXIMAUX).stream()
                .collect(Collectors.groupingBy(cas -> cas.patientId(), Collectors.mapping(cas -> new Diagnostic(cas.casId(), cas.programmeId(),
                        cas.debut(), "NOSOCOMIALE".equals(cas.acquisition())), Collectors.toList())));
        return deces.stream().map(un -> new Evalue(un, parPatient.getOrDefault(un.patientId(), List.of()))).toList();
    }

    private static RapportMortaliteVue.Totaux totaux(List<Evalue> evalues) {
        return new RapportMortaliteVue.Totaux(evalues.size(), evalues.stream().filter(evalue -> evalue.estAssocie).count(), evalues.stream()
                .filter(evalue -> Imputabilite.ATTRIBUABLE.name().equals(evalue.deces.constat().imputabilite())).count());
    }

    private Page<LigneMortaliteVue> page(LocataireId locataire, List<Evalue> evalues, Pagination pagination) {
        List<LigneMortaliteVue> lignes = evalues.stream().skip(pagination.decalage()).limit(pagination.taille())
                .map(evalue -> ligne(locataire, evalue)).toList();
        return new Page<>(lignes, pagination.page(), pagination.taille(), evalues.size());
    }

    private LigneMortaliteVue ligne(LocataireId locataire, Evalue evalue) {
        DecesVue deces = evalue.deces;
        List<LigneMortaliteVue.Portage> portages = statut.actifsLe(locataire, deces.patientId().toString(), deces.constat().date()).stream()
                .map(portage -> new LigneMortaliteVue.Portage(portage.agentId(), portage.debut())).toList();
        return new LigneMortaliteVue(deces, portages, evalue.diagnostics.stream().map(diagnostic -> new LigneMortaliteVue.Diagnostic(
                diagnostic.cas(), diagnostic.programme(), diagnostic.debut(), diagnostic.estNosocomial())).toList(), evalue.estAssocie);
    }
}

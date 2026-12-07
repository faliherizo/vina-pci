package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.ReprendrePortageCommande;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reprend un portage d'un système source (ST-47, ADR 0050) : patient du tenant exigé d'abord ({@code alerte.patient.introuvable},
 * API1), codes de l'agent et du motif de fin traduits par les correspondances du
 * référentiel dans les catalogues désignés (MT-04), début non futur ; un portage du même patient, du même agent et du même début est
 * un doublon (reprise relançable, B.7.18). Seul un portage encore actif est signalé (ST-28) : un portage historique levé ne l'est pas.
 */
public class ReprendrePortageGestionnaire {

    static final String AGENT_SANS_CORRESPONDANCE = "alerte.reprise.agent-sans-correspondance";
    static final String MOTIF_SANS_CORRESPONDANCE = "alerte.reprise.motif-sans-correspondance";

    private final PortageRepository portages;
    private final ParametresAlerteRepository parametres;
    private final Voisins voisins;
    private final DeclarerPortageGestionnaire.Services services;

    /** Ports publiés des modules voisins : catalogues (correspondances) et patients du tenant. */
    public record Voisins(ValeursCatalogue catalogues, RepertoirePatients patients) {
    }

    public ReprendrePortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres, Voisins voisins,
                                        DeclarerPortageGestionnaire.Services services) {
        this.portages = portages;
        this.parametres = parametres;
        this.voisins = voisins;
        this.services = services;
    }

    public IssueReprisePortageVue traiter(ReprendrePortageCommande commande) {
        LocataireId locataire = commande.locataire();
        PortageReprisVue repris = commande.portage();
        if (!voisins.patients().existe(locataire, repris.patient().toString())) {
            throw new PatientInconnu();
        }
        ParametresAlerte.Designation designation = parametres.charger(locataire).designation();
        Optional<UUID> agent = traduire(locataire, designation.agents(), repris.source().systeme(), repris.source().agent());
        Optional<Optional<UUID>> motif = repris.levee()
                .map(levee -> traduire(locataire, designation.motifsFin(), repris.source().systeme(), levee.motif()));
        exigerValide(repris, agent, motif);
        PatientRef patient = new PatientRef(repris.patient());
        ValeurRef agentRepris = new ValeurRef(agent.orElseThrow());
        if (estDejaPresent(locataire, patient, agentRepris, repris)) {
            return IssueReprisePortageVue.DOUBLON;
        }
        Signature signature = new Signature(repris.auteur(), services.horloge().maintenant());
        Portage portage = Portage.declarer(new PortageId(services.generateur().nouveau()), locataire,
                new Portage.Declaration(patient, agentRepris, repris.debut(), Optional.empty(), signature));
        repris.levee().ifPresent(levee -> portage.lever(new LeveePortage(levee.fin(),
                new ValeurRef(motif.orElseThrow().orElseThrow()), signature)));
        portages.ajouter(portage);
        annoter(locataire, portage.id(), repris.origine());
        if (portage.levee().isEmpty()) {
            services.publicateur().publier(portage.signal(services.horloge().maintenant()));
        }
        return IssueReprisePortageVue.REPRIS;
    }

    /** Conserve les notes et le prélèvement d'origine d'un portage repris (ST-54), s'il y en a. */
    private void annoter(LocataireId locataire, PortageId id, PortageReprisVue.Origine lue) {
        OriginePortage origine = new OriginePortage(lue.notes(), lue.prelevementLe(), lue.resultat());
        if (!origine.estVide()) {
            portages.annoter(locataire, id, origine);
        }
    }

    private Optional<UUID> traduire(LocataireId locataire, Optional<CatalogueRef> catalogue, String systeme, String code) {
        return catalogue.flatMap(designe -> voisins.catalogues().resoudre(locataire, designe.valeur().toString(), systeme, code))
                .map(ValeurCatalogueVue::id);
    }

    private void exigerValide(PortageReprisVue repris, Optional<UUID> agent, Optional<Optional<UUID>> motif) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (agent.isEmpty()) {
            erreurs.add(new ErreurChamp("agent", AGENT_SANS_CORRESPONDANCE));
        }
        if (repris.debut().isAfter(services.horloge().aujourdhui())) {
            erreurs.add(new ErreurChamp("debut", DeclarerPortageGestionnaire.DEBUT_FUTUR));
        }
        if (motif.isPresent() && motif.get().isEmpty()) {
            erreurs.add(new ErreurChamp("motifFin", MOTIF_SANS_CORRESPONDANCE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    private boolean estDejaPresent(LocataireId locataire, PatientRef patient, ValeurRef agent, PortageReprisVue repris) {
        return portages.actifsLe(locataire, patient, repris.debut()).stream().map(Portage::declaration)
                .anyMatch(declaration -> declaration.agent().equals(agent) && declaration.debut().equals(repris.debut()));
    }
}

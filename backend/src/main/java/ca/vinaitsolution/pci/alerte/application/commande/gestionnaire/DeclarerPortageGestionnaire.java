package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.DeclarerPortageCommande;
import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.surveillance.application.port.RepertoireCas;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Déclare un portage (ST-05, règles 1 et 5) : patient du tenant, agent en vigueur du catalogue désigné, début non futur, cas cité
 * du même patient. Toutes les erreurs de champ sont rendues ensemble.
 */
public class DeclarerPortageGestionnaire {

    static final String AGENT_REQUIS = "alerte.portage.agent-requis";
    static final String AGENT_INCONNU = "alerte.portage.agent-inconnu";
    static final String DEBUT_REQUIS = "alerte.portage.debut-requis";
    static final String DEBUT_FUTUR = "alerte.portage.debut-futur";
    static final String CAS_INCONNU = "alerte.portage.cas-inconnu";

    private final PortageRepository portages;
    private final ParametresAlerteRepository parametres;
    private final Voisins voisins;
    private final Services services;

    /** Ports publiés des modules voisins : patients et cas de surveillance. */
    public record Voisins(RepertoirePatients patients, RepertoireCas cas, ValeursAlerteGestionnaire valeurs) {
    }

    /** Services techniques injectés : identifiants, horloge et publication du mouvement (ST-28). */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge, PublicateurEvenements publicateur) {
    }

    public DeclarerPortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres, Voisins voisins,
                                       Services services) {
        this.portages = portages;
        this.parametres = parametres;
        this.voisins = voisins;
        this.services = services;
    }

    public PortageId traiter(DeclarerPortageCommande commande) {
        LocataireId locataire = commande.locataire();
        if (!voisins.patients().existe(locataire, commande.patient().toString())) {
            throw new PatientInconnu();
        }
        SaisiePortageVue saisie = commande.saisie();
        List<ErreurChamp> erreurs = Stream.of(erreurAgent(locataire, saisie), erreurDebut(saisie), erreurCas(commande))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        Portage portage = Portage.declarer(new PortageId(services.generateur().nouveau()), locataire, new Portage.Declaration(
                new PatientRef(commande.patient()), new ValeurRef(saisie.agent().orElseThrow()), saisie.debut().orElseThrow(),
                saisie.cas().map(CasRef::new), new Signature(commande.auteur(), services.horloge().maintenant())));
        portages.ajouter(portage);
        services.publicateur().publier(portage.signal(services.horloge().maintenant()));
        return portage.id();
    }

    private Optional<ErreurChamp> erreurAgent(LocataireId locataire, SaisiePortageVue saisie) {
        if (saisie.agent().isEmpty()) {
            return Optional.of(new ErreurChamp("agentId", AGENT_REQUIS));
        }
        return voisins.valeurs().enVigueur(locataire, parametres.charger(locataire).designation().agents())
                .contains(saisie.agent().get()) ? Optional.empty() : Optional.of(new ErreurChamp("agentId", AGENT_INCONNU));
    }

    private Optional<ErreurChamp> erreurDebut(SaisiePortageVue saisie) {
        if (saisie.debut().isEmpty()) {
            return Optional.of(new ErreurChamp("debut", DEBUT_REQUIS));
        }
        return saisie.debut().get().isAfter(services.horloge().aujourdhui())
                ? Optional.of(new ErreurChamp("debut", DEBUT_FUTUR)) : Optional.empty();
    }

    private Optional<ErreurChamp> erreurCas(DeclarerPortageCommande commande) {
        Optional<UUID> cas = commande.saisie().cas();
        return cas.filter(cite -> !voisins.cas().concerne(commande.locataire(), cite.toString(), commande.patient().toString()))
                .map(inconnu -> new ErreurChamp("casId", CAS_INCONNU));
    }
}

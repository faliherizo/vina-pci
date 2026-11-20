package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.application.commande.DeclarerCasCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;

import java.util.Optional;
import java.util.UUID;

/** Déclare un cas (ST-02, CA-5 ; EF-002, EF-014) : patient du tenant, saisie contrôlée, état initial du workflow. */
public class DeclarerCasGestionnaire {

    static final String PATIENT_REQUIS = "surveillance.cas.patient-requis";

    private final ContexteCasGestionnaire contexte;
    private final ControleSaisieCasGestionnaire controle;
    private final Services services;

    /** Identifiants, horloge et calcul de l'acquisition (ST-17). */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge, AcquisitionCasGestionnaire acquisition) {
    }

    public DeclarerCasGestionnaire(ContexteCasGestionnaire contexte, ControleSaisieCasGestionnaire controle, Services services) {
        this.contexte = contexte;
        this.controle = controle;
        this.services = services;
    }

    public CasId traiter(DeclarerCasCommande commande) {
        UUID patient = commande.patient().orElseThrow(() -> ValidationEchouee.surLeChamp("patientId", PATIENT_REQUIS));
        contexte.exigerPatient(commande.locataire(), patient);
        ConstatCas saisi = controle.constat(commande.locataire(), commande.saisie());
        Optional<SejourRefVue> sejour = services.acquisition().sejourEnCours(commande.locataire(), patient, saisi.debut());
        ConstatCas constat = saisi.rattache(services.acquisition().pourResultat(commande.locataire(), sejour, saisi.debut().atStartOfDay()),
                sejour.map(SejourRefVue::id).map(SejourRef::new));
        Cas cas = Cas.declarer(new Cas.Identite(new CasId(services.generateur().nouveau()), commande.locataire(),
                new PatientRef(patient)), constat, commande.auteur(), services.horloge().maintenant());
        contexte.depot().ajouter(cas);
        return cas.id();
    }
}

package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.application.commande.DeclarerCasCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;

import java.util.UUID;

/** Déclare un cas (ST-02, CA-5 ; EF-002, EF-014) : patient du tenant, saisie contrôlée, état initial du workflow. */
public class DeclarerCasGestionnaire {

    static final String PATIENT_REQUIS = "surveillance.cas.patient-requis";

    private final ContexteCasGestionnaire contexte;
    private final ControleSaisieCasGestionnaire controle;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public DeclarerCasGestionnaire(ContexteCasGestionnaire contexte, ControleSaisieCasGestionnaire controle,
                                   GenerateurIdentifiant generateur, Horloge horloge) {
        this.contexte = contexte;
        this.controle = controle;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public CasId traiter(DeclarerCasCommande commande) {
        UUID patient = commande.patient().orElseThrow(() -> ValidationEchouee.surLeChamp("patientId", PATIENT_REQUIS));
        contexte.exigerPatient(commande.locataire(), patient);
        ConstatCas constat = controle.constat(commande.locataire(), commande.saisie());
        Cas cas = Cas.declarer(new Cas.Identite(new CasId(generateur.nouveau()), commande.locataire(),
                new PatientRef(patient)), constat, commande.auteur(), horloge.maintenant());
        contexte.depot().ajouter(cas);
        return cas.id();
    }
}

package ca.vinaitsolution.pci.parcours.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.parcours.application.commande.AdmettreCommande;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.util.UUID;

/** Ouvre un séjour par son admission (ST-01, A01) ; l'unicité du numéro de visite est garantie par la base. */
public class AdmettreGestionnaire {

    private final SejourRepository sejours;
    private final GenerateurIdentifiant generateur;

    public AdmettreGestionnaire(SejourRepository sejours, GenerateurIdentifiant generateur) {
        this.sejours = sejours;
        this.generateur = generateur;
    }

    public SejourId traiter(AdmettreCommande commande) {
        AdmissionVue admission = commande.admission();
        Sejour sejour = Sejour.admettre(new SejourId(generateur.nouveau()), commande.locataire(),
                new ContexteSejour(new PatientRef(UUID.fromString(admission.patientId())),
                        new InstallationRef(UUID.fromString(admission.installationId())),
                        new NumeroVisite(admission.numeroVisite())),
                new Mouvement(new UniteRef(UUID.fromString(admission.uniteId())), admission.moment(), NatureMouvement.ADMISSION));
        sejours.ajouter(sejour);
        return sejour.id();
    }
}

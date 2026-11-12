package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.EmettreAlertesCommande;
import ca.vinaitsolution.pci.alerte.application.vue.MouvementVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.alerte.domaine.evenement.AlerteEmise;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.application.port.Horloge;

/**
 * Émet une alerte vers l'installation de destination pour chaque portage actif du patient à la date du mouvement (ST-05, règle 2,
 * CA-1, CA-2) ; au plus une par portage et par mouvement (CA-5 : message rejoué).
 */
public class EmettreAlertesGestionnaire {

    private final PortageRepository portages;
    private final AlerteRepository alertes;
    private final Services services;
    private final PublicateurEvenements publicateur;

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public EmettreAlertesGestionnaire(PortageRepository portages, AlerteRepository alertes, Services services, PublicateurEvenements publicateur) {
        this.portages = portages;
        this.alertes = alertes;
        this.services = services;
        this.publicateur = publicateur;
    }

    public void traiter(EmettreAlertesCommande commande) {
        MouvementVue recu = commande.mouvement();
        MouvementRef mouvement = new MouvementRef(new SejourRef(recu.sejour()), new InstallationRef(recu.installation()),
                recu.nature(), recu.moment());
        for (Portage portage : portages.actifsLe(commande.locataire(), new PatientRef(recu.patient()), recu.moment().toLocalDate())) {
            if (!alertes.existe(commande.locataire(), portage.id(), mouvement)) {
                AlerteId id = new AlerteId(services.generateur().nouveau());
                alertes.ajouter(Alerte.emettre(new Alerte.Emission(id, commande.locataire(), services.horloge().maintenant()), portage, mouvement));
                publicateur.publier(new AlerteEmise(commande.locataire(), id.valeur()));
            }
        }
    }
}

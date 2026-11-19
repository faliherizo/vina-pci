package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.DeclarerPortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.MettreContactsSousSuiviCommande;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.UUID;

/**
 * Met des contacts sous suivi (ST-17, règle 3) : chaque patient reçoit un portage de l'agent choisi, validé comme toute déclaration
 * (ST-05) ; un patient déjà suivi pour cet agent n'est pas dupliqué. Rend le nombre de suivis créés.
 */
public class MettreContactsSousSuiviGestionnaire {

    static final String CONTACTS_REQUIS = "alerte.contacts.contacts-requis";
    static final int MAXIMUM = 200;

    private final DeclarerPortageGestionnaire declaration;
    private final PortageRepository portages;
    private final Horloge horloge;

    public MettreContactsSousSuiviGestionnaire(DeclarerPortageGestionnaire declaration, PortageRepository portages, Horloge horloge) {
        this.declaration = declaration;
        this.portages = portages;
        this.horloge = horloge;
    }

    public int traiter(MettreContactsSousSuiviCommande commande) {
        if (commande.patients().isEmpty() || commande.patients().size() > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("patients", CONTACTS_REQUIS);
        }
        int crees = 0;
        for (UUID patient : commande.patients().stream().distinct().toList()) {
            if (!estDejaSuivi(commande, patient)) {
                declaration.traiter(new DeclarerPortageCommande(commande.locataire(), patient, commande.saisie(), commande.auteur()));
                crees++;
            }
        }
        return crees;
    }

    private boolean estDejaSuivi(MettreContactsSousSuiviCommande commande, UUID patient) {
        return commande.saisie().agent().map(agent -> portages.actifsLe(commande.locataire(), new PatientRef(patient), horloge.aujourdhui())
                .stream().anyMatch(portage -> portage.declaration().agent().valeur().equals(agent))).orElse(false);
    }
}

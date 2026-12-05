package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.EvenementNonPrisEnCharge;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageActes;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;

import java.util.UUID;

/**
 * Applique un message d'actes {@code BAR^P12} (ST-46, réponses C-52 et C-79) : rapprochement du patient comme pour un ADT ou un ORU,
 * installation du connecteur ou de l'établissement du message (ST-30), puis remise des actes au module exposition. Traité si au moins
 * une exposition est créée ; sans effet sinon (aucune correspondance, actes déjà reçus).
 */
public class TraitementActesGestionnaire {

    static final String ACTES = "P12";

    private final RepertoireInstallations installations;
    private final RapprochementPatientGestionnaire rapprochement;
    private final EnregistrementActes actes;

    public TraitementActesGestionnaire(RepertoireInstallations installations, RapprochementPatientGestionnaire rapprochement,
                                       EnregistrementActes actes) {
        this.installations = installations;
        this.rapprochement = rapprochement;
        this.actes = actes;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageActes message) {
        if (!ACTES.equals(message.evenement())) {
            throw new EvenementNonPrisEnCharge();
        }
        LocataireId locataire = connecteur.locataire();
        UUID patient = UUID.fromString(rapprochement.rapprocher(connecteur, message.patient()));
        UUID installation = connecteur.installationDe(message.etablissement(),
                code -> installations.installationDeCode(locataire, code).map(InstallationVue::id));
        int creees = actes.enregistrer(locataire, new ActesRecusVue(patient, installation, connecteur.parametres().systemeSource(),
                message.actes().stream().map(acte -> new ActesRecusVue.Acte(acte.code(), acte.moment(), acte.chirurgien())).toList()));
        return creees > 0 ? StatutMessage.TRAITE : StatutMessage.SANS_EFFET;
    }
}

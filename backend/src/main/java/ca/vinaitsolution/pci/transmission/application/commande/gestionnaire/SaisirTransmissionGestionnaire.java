package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;
import ca.vinaitsolution.pci.transmission.application.commande.SaisirTransmissionCommande;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.exception.SaisieManuelleImpossible;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

/**
 * Marque une déclaration saisie à la main dans SI-SPIN (ST-76, CA-4, réponses E-115 et E-117) : auteur et moment conservés, aucun
 * envoi ensuite ; inconnue ou d'un autre tenant : introuvable ; saisie ou reprise entre-temps par quelqu'un d'autre : conflit.
 */
public class SaisirTransmissionGestionnaire {

    public static final String INTROUVABLE = "transmission.introuvable";

    private final TransmissionRepository transmissions;
    private final Horloge horloge;

    public SaisirTransmissionGestionnaire(TransmissionRepository transmissions, Horloge horloge) {
        this.transmissions = transmissions;
        this.horloge = horloge;
    }

    public void traiter(SaisirTransmissionCommande commande) {
        Transmission transmission = transmissions.charger(commande.locataire(), new TransmissionId(commande.transmission()))
                .orElseThrow(() -> new RessourceIntrouvable(INTROUVABLE));
        StatutTransmission lu = transmission.suivi().statut();
        transmission.saisieManuellement(commande.auteur(), horloge.maintenant());
        if (!transmissions.mettreAJourSiEncore(transmission, lu)) {
            throw new SaisieManuelleImpossible();
        }
    }
}

package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionCommande;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.util.Optional;

/** Prépare une transmission dans la transaction de la décision (ST-07 a, règles 1 et 2, CA-1, CA-4) : seulement si le tenant l'a désignée. */
public class PreparerTransmissionGestionnaire {

    private final DesignationRepository designations;
    private final TransmissionRepository transmissions;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public PreparerTransmissionGestionnaire(DesignationRepository designations, TransmissionRepository transmissions, GenerateurIdentifiant generateur,
                                            Horloge horloge) {
        this.designations = designations;
        this.transmissions = transmissions;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public Optional<TransmissionId> traiter(PreparerTransmissionCommande commande) {
        if (!designations.charger(commande.locataire()).declenche(commande.charge().etat(), commande.charge().programme())) {
            return Optional.empty();
        }
        TransmissionId id = new TransmissionId(generateur.nouveau());
        transmissions.ajouter(Transmission.preparer(new Transmission.Identite(id, commande.locataire(), DestinationTransmission.SI_SPIN,
                commande.charge(), horloge.maintenant())));
        return Optional.of(id);
    }
}

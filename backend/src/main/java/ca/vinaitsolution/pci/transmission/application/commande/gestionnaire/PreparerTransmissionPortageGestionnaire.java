package ca.vinaitsolution.pci.transmission.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionPortageCommande;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Prépare le renvoi d'un mouvement de portage au système d'admission (ST-28, A.4.3, ADR 0038) : seulement si le tenant l'a activé.
 * L'installation est celle du séjour en cours le jour du mouvement (H-2) ; sans séjour, elle reste absente et la distribution passe la
 * transmission en exception « données incomplètes ».
 */
public class PreparerTransmissionPortageGestionnaire {

    private final DesignationRepository designations;
    private final TransmissionRepository transmissions;
    private final RepertoireSejours sejours;
    private final Services services;

    /** Identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public PreparerTransmissionPortageGestionnaire(DesignationRepository designations, TransmissionRepository transmissions,
                                                   RepertoireSejours sejours, Services services) {
        this.designations = designations;
        this.transmissions = transmissions;
        this.sejours = sejours;
        this.services = services;
    }

    public Optional<TransmissionId> traiter(PreparerTransmissionPortageCommande commande) {
        if (!designations.charger(commande.locataire()).portagesVersAdmission()) {
            return Optional.empty();
        }
        PreparerTransmissionPortageCommande.Portage portage = commande.portage();
        ChargePortage charge = new ChargePortage(portage.id(), portage.patient(), portage.agent(),
                installation(commande.locataire(), portage.patient(), commande.date()), commande.mouvement(), commande.date(),
                commande.survenuLe());
        TransmissionId id = new TransmissionId(services.generateur().nouveau());
        transmissions.ajouter(Transmission.preparer(new Transmission.Identite(id, commande.locataire(), DestinationTransmission.ADMISSION,
                charge, services.horloge().maintenant())));
        return Optional.of(id);
    }

    /** Séjour en cours en fin de journée (admis ce jour-là), sinon en début de journée (sorti ce jour-là). */
    private Optional<UUID> installation(LocataireId locataire, UUID patient, LocalDate jour) {
        return sejours.enCoursLe(locataire, patient.toString(), jour.atTime(LocalTime.MAX))
                .or(() -> sejours.enCoursLe(locataire, patient.toString(), jour.atStartOfDay()))
                .map(SejourRefVue::installationId);
    }
}

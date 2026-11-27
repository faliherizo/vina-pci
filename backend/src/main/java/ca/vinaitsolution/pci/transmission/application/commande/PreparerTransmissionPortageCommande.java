package ca.vinaitsolution.pci.transmission.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Un portage vient de commencer ou de finir (ST-28) : à renvoyer au système d'admission si le tenant l'a activé. */
public record PreparerTransmissionPortageCommande(LocataireId locataire, Portage portage, ChargePortage.Mouvement mouvement, LocalDate date,
                                                  Instant survenuLe) {

    /** Portage, patient et agent, identifiants internes. */
    public record Portage(UUID id, UUID patient, UUID agent) {
    }
}

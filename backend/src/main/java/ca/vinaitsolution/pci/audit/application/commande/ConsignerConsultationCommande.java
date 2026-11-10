package ca.vinaitsolution.pci.audit.application.commande;

import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record ConsignerConsultationCommande(LocataireId locataire, Acteur acteur, Objet objet,
                                            Optional<String> motif) {

    /** Nature et éléments consultés. */
    public record Objet(NatureConsultation nature, UUID patient, UUID element) {
    }
}

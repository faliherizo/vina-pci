package ca.vinaitsolution.pci.exposition.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ExpositionRepository {

    void ajouter(Exposition exposition);

    Optional<Exposition> charger(LocataireId locataire, ExpositionId exposition);

    void mettreAJour(Exposition exposition);

    /** Vrai si le patient a déjà une exposition de ce type commencée à ce moment (actes reçus deux fois, ST-46). */
    boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut);
}

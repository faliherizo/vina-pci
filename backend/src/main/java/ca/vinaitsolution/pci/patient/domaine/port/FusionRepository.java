package ca.vinaitsolution.pci.patient.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Optional;

/** Fusions de dossiers d'un tenant (ST-38, ADR 0041). */
public interface FusionRepository {

    void ajouter(FusionPatients fusion);

    /** Enregistre la défusion d'une fusion existante. */
    void enregistrer(FusionPatients fusion);

    Optional<FusionPatients> trouver(LocataireId locataire, FusionId id);

    /** Fusion active qui absorbe ce dossier, s'il y en a une (au plus une par construction). */
    Optional<FusionPatients> activeAbsorbant(LocataireId locataire, PatientId absorbe);
}

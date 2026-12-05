package ca.vinaitsolution.pci.patient.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Fusions de dossiers d'un tenant (ST-38, ADR 0041). */
public interface FusionRepository {

    void ajouter(FusionPatients fusion);

    /** Enregistre la défusion d'une fusion existante. */
    void enregistrer(FusionPatients fusion);

    Optional<FusionPatients> trouver(LocataireId locataire, FusionId id);

    /** Fusion active qui absorbe ce dossier, s'il y en a une (au plus une par construction). */
    Optional<FusionPatients> activeAbsorbant(LocataireId locataire, PatientId absorbe);

    /** Dossiers absorbés par une fusion active de l'un de ces survivants, les plus anciennement fusionnés d'abord (ST-38 b). */
    List<PatientId> absorbesActifs(LocataireId locataire, Set<PatientId> survivants);
}

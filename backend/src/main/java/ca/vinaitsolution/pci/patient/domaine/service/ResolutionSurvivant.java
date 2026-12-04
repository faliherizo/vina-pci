package ca.vinaitsolution.pci.patient.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Optional;

/** Survivant final d'un dossier : on suit les fusions actives jusqu'à un dossier qui n'est absorbé par aucune (ADR 0041). */
public class ResolutionSurvivant {

    /**
     * Borne de sécurité : une boucle est impossible par construction (une fusion relie toujours deux survivants finals) ; une
     * chaîne plus longue ne peut venir que d'une donnée corrompue, et interrompt le traitement plutôt que de boucler.
     */
    static final int LONGUEUR_MAXIMALE = 64;

    private final FusionRepository fusions;

    public ResolutionSurvivant(FusionRepository fusions) {
        this.fusions = fusions;
    }

    public PatientId survivant(LocataireId locataire, PatientId dossier) {
        PatientId courant = dossier;
        for (int pas = 0; pas < LONGUEUR_MAXIMALE; pas++) {
            Optional<FusionPatients> fusion = fusions.activeAbsorbant(locataire, courant);
            if (fusion.isEmpty()) {
                return courant;
            }
            courant = fusion.get().parties().survivant();
        }
        throw new IllegalStateException("Chaîne de fusions sans fin");
    }
}

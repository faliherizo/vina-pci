package ca.vinaitsolution.pci.patient.domaine.service;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Dossiers réunis sous un dossier (ST-38 b, ADR 0047) : lui-même, puis chaque dossier qu'il a absorbé par une fusion active, génération
 * par génération. On descend les fusions sans jamais remonter : un dossier absorbé ne réunit pas son survivant.
 */
public class ReunionDossiers {

    /** Même borne que {@link ResolutionSurvivant} : une chaîne plus longue ne peut venir que d'une donnée corrompue. */
    static final int GENERATIONS_MAXIMALES = 64;

    private final FusionRepository fusions;

    public ReunionDossiers(FusionRepository fusions) {
        this.fusions = fusions;
    }

    public List<PatientId> dossiers(LocataireId locataire, PatientId dossier) {
        Set<PatientId> reunis = new LinkedHashSet<>(List.of(dossier));
        Set<PatientId> generation = Set.of(dossier);
        for (int rang = 0; rang <= GENERATIONS_MAXIMALES; rang++) {
            List<PatientId> absorbes = new ArrayList<>(fusions.absorbesActifs(locataire, generation));
            absorbes.removeAll(reunis);
            if (absorbes.isEmpty()) {
                return List.copyOf(reunis);
            }
            reunis.addAll(absorbes);
            generation = Set.copyOf(absorbes);
        }
        throw new IllegalStateException("Chaîne de fusions sans fin");
    }
}

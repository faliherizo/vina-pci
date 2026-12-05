package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Fusions en mémoire, par tenant et identifiant ; même contrat observable que l'adaptateur JPA. */
public final class FusionRepositoryMemoire implements FusionRepository {

    private record Cle(LocataireId locataire, FusionId id) {
    }

    private final Map<Cle, FusionPatients> fusions = new LinkedHashMap<>();

    @Override
    public void ajouter(FusionPatients fusion) {
        fusions.put(new Cle(fusion.locataire(), fusion.id()), copie(fusion));
    }

    @Override
    public void enregistrer(FusionPatients fusion) {
        fusions.computeIfPresent(new Cle(fusion.locataire(), fusion.id()), (cle, existante) -> copie(fusion));
    }

    @Override
    public Optional<FusionPatients> trouver(LocataireId locataire, FusionId id) {
        return Optional.ofNullable(fusions.get(new Cle(locataire, id))).map(FusionRepositoryMemoire::copie);
    }

    @Override
    public Optional<FusionPatients> activeAbsorbant(LocataireId locataire, PatientId absorbe) {
        return fusions.values().stream().filter(fusion -> fusion.locataire().equals(locataire) && fusion.estActive()
                && fusion.parties().absorbe().equals(absorbe)).findFirst().map(FusionRepositoryMemoire::copie);
    }

    @Override
    public List<PatientId> absorbesActifs(LocataireId locataire, Set<PatientId> survivants) {
        return fusions.values().stream().filter(fusion -> fusion.locataire().equals(locataire) && fusion.estActive()
                        && survivants.contains(fusion.parties().survivant()))
                .sorted(Comparator.comparing((FusionPatients fusion) -> fusion.historique().application().le())
                        .thenComparing(fusion -> fusion.parties().absorbe().valeur().toString()))
                .map(fusion -> fusion.parties().absorbe()).toList();
    }

    /** Copie défensive : une modification non enregistrée ne doit pas se voir, comme avec la base. */
    private static FusionPatients copie(FusionPatients fusion) {
        return new FusionPatients(fusion.locataire(), fusion.id(), fusion.parties(), fusion.historique());
    }
}

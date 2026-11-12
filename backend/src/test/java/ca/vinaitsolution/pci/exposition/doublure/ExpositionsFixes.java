package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Port publié des expositions, fixé par le test (surveillance : critère d'exposition, ST-03 bis). Aucune par défaut. */
public final class ExpositionsFixes implements RepertoireExpositions {

    private final List<ExpositionObservee> expositions = new ArrayList<>();
    private Optional<String> catalogue = Optional.empty();

    public void designer(String catalogueTypes) {
        catalogue = Optional.of(catalogueTypes);
    }

    public void ajouter(ExpositionObservee exposition) {
        expositions.add(exposition);
    }

    @Override
    public Optional<String> catalogueTypes(LocataireId locataire) {
        return catalogue;
    }

    @Override
    public List<ExpositionObservee> commenceesAvant(LocataireId locataire, String patientId, LocalDateTime moment) {
        return expositions.stream().filter(exposition -> !exposition.debut().isAfter(moment))
                .sorted(Comparator.comparing(ExpositionObservee::debut).reversed()).limit(BORNE).toList();
    }
}

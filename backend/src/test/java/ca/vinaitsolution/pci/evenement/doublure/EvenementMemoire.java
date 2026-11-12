package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Événements en mémoire, même contrat que l'adaptateur JPA (du plus récent au plus ancien). */
public final class EvenementMemoire implements EvenementRepository, EvenementLecture {

    private final List<EvenementPatient> evenements = new ArrayList<>();

    public List<EvenementPatient> evenements() {
        return List.copyOf(evenements);
    }

    @Override
    public void ajouter(EvenementPatient evenement) {
        evenements.add(evenement);
    }

    @Override
    public Page<EvenementVue> duPatient(LocataireId locataire, String patientId, Pagination pagination) {
        List<EvenementVue> tous = evenements.stream().filter(evenement -> evenement.locataire().equals(locataire)
                && evenement.contexte().patient().valeur().toString().equals(patientId))
                .sorted(Comparator.comparing((EvenementPatient evenement) -> evenement.contexte().moment()).reversed())
                .map(EvenementMemoire::vue).toList();
        return new Page<>(tous.stream().skip(pagination.decalage()).limit(pagination.taille()).toList(), pagination.page(), pagination.taille(),
                tous.size());
    }

    private static EvenementVue vue(EvenementPatient evenement) {
        return new EvenementVue(evenement.id().valeur(), evenement.contexte().formulaire().id(), evenement.contexte().formulaire().version(),
                evenement.contexte().installation().valeur(), evenement.contexte().moment(), evenement.valeurs(),
                new EvenementVue.Declaration(evenement.declaration().acteur().sujet(), evenement.declaration().le()));
    }
}

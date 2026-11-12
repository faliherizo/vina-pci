package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Doublure du port publié de surveillance : cas d'un seul tenant, lus comme l'adaptateur (bornés, récents d'abord). */
public final class ObservationCasMemoire implements ObservationCas {

    private final LocataireId locataire;
    private final List<CasObserveVue> cas = new ArrayList<>();

    public ObservationCasMemoire(LocataireId locataire) {
        this.locataire = locataire;
    }

    public CasObserveVue ajouter(UUID programme, Optional<UUID> installation, LocalDate debut) {
        CasObserveVue observe = new CasObserveVue(UUID.randomUUID(), UUID.randomUUID(), programme, installation, debut);
        cas.add(observe);
        return observe;
    }

    @Override
    public List<CasObserveVue> observes(LocataireId demande, Set<UUID> identifiants) {
        return cas.stream().filter(observe -> demande.equals(locataire) && identifiants.contains(observe.id())).toList();
    }

    @Override
    public List<CasObserveVue> recents(LocataireId demande, Set<UUID> programmes, LocalDate depuis) {
        return cas.stream().filter(observe -> demande.equals(locataire) && programmes.contains(observe.programmeId())
                        && !observe.debut().isBefore(depuis))
                .sorted(Comparator.comparing(CasObserveVue::debut).reversed()).limit(BORNE_RECENTS).toList();
    }
}

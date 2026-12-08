package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des rendez-vous (ST-51) ; mêmes contrats que les adaptateurs JPA (RendezVousRepositoryContrat). */
public final class RendezVousMemoire implements RendezVousRepository, RendezVousLecture {

    private final Map<RendezVousId, RendezVous> rendezVous = new HashMap<>();

    @Override
    public Optional<RendezVous> parReference(LocataireId locataire, ReferenceRendezVous reference) {
        return rendezVous.values().stream().filter(connu -> connu.locataire().equals(locataire))
                .filter(connu -> connu.origine().reference().equals(reference)).findFirst().map(RendezVousMemoire::copie);
    }

    @Override
    public void ajouter(RendezVous nouveau) {
        rendezVous.put(nouveau.id(), copie(nouveau));
    }

    @Override
    public void mettreAJour(RendezVous modifie) {
        rendezVous.put(modifie.id(), copie(modifie));
    }

    @Override
    public Page<RendezVousAttenduVue> attendus(LocataireId locataire, CriteresRendezVousAttendus criteres) {
        Pagination pagination = criteres.pagination();
        List<RendezVousAttenduVue> attendus = rendezVous.values().stream().filter(connu -> connu.locataire().equals(locataire))
                .filter(RendezVous::estPorteurAttendu)
                .filter(connu -> !connu.etat().planification().debut().isBefore(criteres.aPartirDu().atStartOfDay()))
                .filter(connu -> criteres.installations()
                        .map(installations -> installations.contains(connu.etat().planification().installation().valeur())).orElse(true))
                .map(RendezVousMemoire::vue)
                .sorted(Comparator.comparing(RendezVousAttenduVue::debut).thenComparing(RendezVousAttenduVue::id)).toList();
        return new Page<>(attendus.stream().skip(pagination.decalage()).limit(pagination.taille()).toList(), pagination.page(),
                pagination.taille(), attendus.size());
    }

    private static RendezVousAttenduVue vue(RendezVous connu) {
        return new RendezVousAttenduVue(connu.id().valeur(), connu.origine().patient().valeur(),
                connu.etat().planification().installation().valeur(), connu.etat().planification().debut(),
                connu.etat().planification().clinique());
    }

    private static RendezVous copie(RendezVous source) {
        return new RendezVous(source.id(), source.locataire(), source.origine(), source.etat());
    }
}

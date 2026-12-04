package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.critere.CriteresLecteurAvis;
import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Doublure des avis, de leurs lectures et de leur lecture paginée (ST-32) ; même contrat que les adaptateurs (AvisContrat). */
public final class AvisMemoire implements AvisRepository, LecturesAvisRepository, AvisLecture {

    private record Lecteur(LocataireId locataire, String sujet) {
    }

    private record Lecture(LocataireId locataire, AvisId avis, String sujet) {
    }

    private final List<Avis> avis = new ArrayList<>();
    private final Set<Lecture> lectures = new HashSet<>();
    private final Map<Lecteur, Instant> reperes = new HashMap<>();

    @Override
    public void ajouter(Avis nouveau) {
        avis.add(nouveau);
    }

    @Override
    public Optional<Avis> trouver(LocataireId locataire, AvisId id) {
        return avis.stream().filter(candidat -> candidat.locataire().equals(locataire) && candidat.id().equals(id)).findFirst();
    }

    @Override
    public void marquerLu(LocataireId locataire, Acteur lecteur, AvisId lu, Instant le) {
        lectures.add(new Lecture(locataire, lu, lecteur.sujet()));
    }

    @Override
    public void toutMarquerLu(LocataireId locataire, Acteur lecteur, Instant le) {
        reperes.merge(new Lecteur(locataire, lecteur.sujet()), le, (ancien, nouveau) -> nouveau.isAfter(ancien) ? nouveau : ancien);
    }

    @Override
    public Page<AvisVue> avis(LocataireId locataire, CriteresLecteurAvis lecteur, Pagination pagination) {
        List<Avis> visibles = visibles(locataire, lecteur);
        List<AvisVue> page = visibles.stream().skip((long) (pagination.page() - 1) * pagination.taille()).limit(pagination.taille())
                .map(un -> new AvisVue(un.id().valeur(), un.type().name(), un.type().chemin(), un.emisLe(), estLu(un, lecteur))).toList();
        return new Page<>(page, pagination.page(), pagination.taille(), visibles.size());
    }

    @Override
    public Optional<Long> nonLus(LocataireId locataire, CriteresLecteurAvis lecteur) {
        return Optional.of(visibles(locataire, lecteur).stream().filter(un -> !estLu(un, lecteur)).count());
    }

    private List<Avis> visibles(LocataireId locataire, CriteresLecteurAvis lecteur) {
        return avis.stream().filter(un -> un.locataire().equals(locataire) && lecteur.types().contains(un.type()))
                .sorted(Comparator.comparing(Avis::emisLe).reversed().thenComparing(un -> un.id().valeur())).toList();
    }

    private boolean estLu(Avis un, CriteresLecteurAvis lecteur) {
        Instant repere = reperes.getOrDefault(new Lecteur(un.locataire(), lecteur.lecteur().sujet()), Instant.EPOCH);
        return !un.emisLe().isAfter(repere) || lectures.contains(new Lecture(un.locataire(), un.id(), lecteur.lecteur().sujet()));
    }
}

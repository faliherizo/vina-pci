package ca.vinaitsolution.pci.notification.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.notification.application.critere.CriteresLecteurAvis;
import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.AvisDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.LectureAvisDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.RepereLectureDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.AvisJpa;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.RepereLectureJpa;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Avis visibles d'un lecteur et compteur de non lus (ST-32), dans la portée du tenant. */
@Repository
public class AvisLectureAdaptateur implements AvisLecture {

    private final AvisDepot avis;
    private final LectureAvisDepot lectures;
    private final RepereLectureDepot reperes;
    private final PorteeLocataire portee;

    public AvisLectureAdaptateur(AvisDepot avis, LectureAvisDepot lectures, RepereLectureDepot reperes, PorteeLocataire portee) {
        this.avis = avis;
        this.lectures = lectures;
        this.reperes = reperes;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AvisVue> avis(LocataireId locataire, CriteresLecteurAvis lecteur, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<AvisJpa> page = avis.visibles(locataire.valeur(), types(lecteur),
                PageRequest.of(pagination.page() - 1, pagination.taille()));
        Instant repere = repere(locataire, lecteur);
        Set<UUID> lus = page.isEmpty() ? Set.of()
                : lectures.lusParmi(locataire.valeur(), lecteur.lecteur().sujet(), page.map(AvisJpa::id).getContent());
        return new Page<>(page.map(ligne -> vue(ligne, !ligne.emisLe().isAfter(repere) || lus.contains(ligne.id()))).getContent(),
                pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> nonLus(LocataireId locataire, CriteresLecteurAvis lecteur) {
        portee.appliquer(locataire);
        return Optional.of(avis.nonLus(locataire.valeur(), types(lecteur), lecteur.lecteur().sujet(), repere(locataire, lecteur)));
    }

    private Instant repere(LocataireId locataire, CriteresLecteurAvis lecteur) {
        return reperes.findById(new RepereLectureJpa.Cle(locataire.valeur(), lecteur.lecteur().sujet())).map(RepereLectureJpa::luJusqua)
                .orElse(Instant.EPOCH);
    }

    private static Set<String> types(CriteresLecteurAvis lecteur) {
        return lecteur.types().stream().map(TypeNotification::name).collect(Collectors.toSet());
    }

    private static AvisVue vue(AvisJpa ligne, boolean estLu) {
        String chemin = TypeNotification.parNom(ligne.type()).map(TypeNotification::chemin).orElse("/");
        return new AvisVue(ligne.id(), ligne.type(), chemin, ligne.emisLe(), estLu);
    }
}

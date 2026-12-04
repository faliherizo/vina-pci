package ca.vinaitsolution.pci.notification.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.LectureAvisDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.RepereLectureDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.LectureAvisJpa;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.RepereLectureJpa;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Lectures et repères de lecture (ST-32, R-3), propres à chaque lecteur, dans la portée du tenant. */
@Repository
public class LecturesAvisRepositoryAdaptateur implements LecturesAvisRepository {

    private final LectureAvisDepot lectures;
    private final RepereLectureDepot reperes;
    private final PorteeLocataire portee;

    public LecturesAvisRepositoryAdaptateur(LectureAvisDepot lectures, RepereLectureDepot reperes, PorteeLocataire portee) {
        this.lectures = lectures;
        this.reperes = reperes;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void marquerLu(LocataireId locataire, Acteur lecteur, AvisId avis, Instant le) {
        portee.appliquer(locataire);
        LectureAvisJpa.Cle cle = new LectureAvisJpa.Cle(locataire.valeur(), avis.valeur(), lecteur.sujet());
        if (!lectures.existsById(cle)) {
            lectures.save(new LectureAvisJpa(cle, le));
        }
    }

    @Override
    @Transactional
    public void toutMarquerLu(LocataireId locataire, Acteur lecteur, Instant le) {
        portee.appliquer(locataire);
        RepereLectureJpa.Cle cle = new RepereLectureJpa.Cle(locataire.valeur(), lecteur.sujet());
        reperes.findById(cle).ifPresentOrElse(repere -> repere.avancer(le), () -> reperes.save(new RepereLectureJpa(cle, le)));
    }
}

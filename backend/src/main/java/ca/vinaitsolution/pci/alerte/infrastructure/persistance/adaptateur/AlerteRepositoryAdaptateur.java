package ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot.AlerteDepot;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot.PortageDepot;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.AlerteJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.PortageJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.mappeur.AlertePersistanceMappeur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Portages et alertes du tenant (Spring Data JPA, ADR 0009) ; rien ne se supprime (EF-018). */
@Repository
public class AlerteRepositoryAdaptateur implements PortageRepository, AlerteRepository {

    private final PortageDepot portages;
    private final AlerteDepot alertes;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public AlerteRepositoryAdaptateur(PortageDepot portages, AlerteDepot alertes, EntityManager entites, PorteeLocataire portee) {
        this.portages = portages;
        this.alertes = alertes;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Portage portage) {
        portee.appliquer(portage.locataire());
        entites.persist(new PortageJpa(portage));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Portage> charger(LocataireId locataire, PortageId portage) {
        portee.appliquer(locataire);
        return portages.findByLocataireIdAndId(locataire.valeur(), portage.valeur()).map(AlertePersistanceMappeur::portage);
    }

    @Override
    @Transactional
    public void mettreAJour(Portage portage) {
        portee.appliquer(portage.locataire());
        portages.findByLocataireIdAndId(portage.locataire().valeur(), portage.id().valeur()).orElseThrow(PortageIntrouvable::new)
                .appliquer(portage);
    }

    @Override
    @Transactional
    public void annoter(LocataireId locataire, PortageId portage, OriginePortage origine) {
        portee.appliquer(locataire);
        portages.findByLocataireIdAndId(locataire.valeur(), portage.valeur()).orElseThrow(PortageIntrouvable::new).annoter(origine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Portage> actifsLe(LocataireId locataire, PatientRef patient, LocalDate jour) {
        portee.appliquer(locataire);
        return portages.actifsLe(locataire.valeur(), patient.valeur(), jour).stream().map(AlertePersistanceMappeur::portage).toList();
    }

    @Override
    @Transactional
    public void ajouter(Alerte alerte) {
        portee.appliquer(alerte.locataire());
        entites.persist(new AlerteJpa(alerte));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, PortageId portage, MouvementRef mouvement) {
        portee.appliquer(locataire);
        return alertes.existsByLocataireIdAndPortageIdAndSejourIdAndMoment(locataire.valeur(), portage.valeur(),
                mouvement.sejour().valeur(), mouvement.moment());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Alerte> charger(LocataireId locataire, AlerteId alerte) {
        portee.appliquer(locataire);
        return alertes.findByLocataireIdAndId(locataire.valeur(), alerte.valeur()).map(AlertePersistanceMappeur::alerte);
    }

    @Override
    @Transactional
    public void mettreAJour(Alerte alerte) {
        portee.appliquer(alerte.locataire());
        alertes.findByLocataireIdAndId(alerte.locataire().valeur(), alerte.id().valeur()).orElseThrow(AlerteIntrouvable::new)
                .appliquer(alerte);
    }
}

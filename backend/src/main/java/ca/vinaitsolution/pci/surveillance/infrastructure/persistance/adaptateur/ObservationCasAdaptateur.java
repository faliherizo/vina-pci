package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasJpa;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Port publié des cas observés (ST-06) : lecture seule, filtrée par tenant, bornée. */
@Repository
public class ObservationCasAdaptateur implements ObservationCas {

    private final CasDepot cas;
    private final PorteeLocataire portee;

    public ObservationCasAdaptateur(CasDepot cas, PorteeLocataire portee) {
        this.cas = cas;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasObserveVue> observes(LocataireId locataire, Set<UUID> identifiants) {
        portee.appliquer(locataire);
        if (identifiants.isEmpty()) {
            return List.of();
        }
        return cas.findByLocataireIdAndIdIn(locataire.valeur(), identifiants).stream().map(ObservationCasAdaptateur::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasObserveVue> recents(LocataireId locataire, Set<UUID> programmes, LocalDate depuis) {
        portee.appliquer(locataire);
        if (programmes.isEmpty()) {
            return List.of();
        }
        return cas.findByLocataireIdAndProgrammeIdInAndDebutGreaterThanEqualOrderByDebutDescIdAsc(locataire.valeur(), programmes,
                depuis, PageRequest.of(0, BORNE_RECENTS)).stream().map(ObservationCasAdaptateur::vue).toList();
    }

    private static CasObserveVue vue(CasJpa jpa) {
        return new CasObserveVue(jpa.id(), jpa.patientId(), jpa.programmeId(), Optional.ofNullable(jpa.installationId()),
                jpa.debut());
    }
}

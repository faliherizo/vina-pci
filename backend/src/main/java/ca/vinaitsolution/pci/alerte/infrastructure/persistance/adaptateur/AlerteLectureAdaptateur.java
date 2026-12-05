package ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot.AlerteDepot;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot.PortageDepot;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.AlerteJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.mappeur.AlertePersistanceMappeur;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public class AlerteLectureAdaptateur implements AlerteLecture {

    private final AlerteDepot alertes;
    private final PortageDepot portages;
    private final PorteeLocataire portee;

    public AlerteLectureAdaptateur(AlerteDepot alertes, PortageDepot portages, PorteeLocataire portee) {
        this.alertes = alertes;
        this.portages = portages;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlerteVue> alertes(LocataireId locataire, FiltreAlertes filtre, Pagination pagination) {
        portee.appliquer(locataire);
        if (filtre.visibles().filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        org.springframework.data.domain.Page<AlerteVue> page = page(locataire.valeur(), filtre,
                PageRequest.of(pagination.page() - 1, pagination.taille())).map(AlertePersistanceMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PortageVue> portages(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<PortageVue> page = portages.findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(
                locataire.valeur(), dossiers.stream().map(PatientRef::valeur).toList(), PageRequest.of(pagination.page() - 1, pagination.taille()))
                .map(AlertePersistanceMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    private org.springframework.data.domain.Page<AlerteJpa> page(UUID locataire, FiltreAlertes filtre, PageRequest demande) {
        if (filtre.visibles().isEmpty()) {
            return filtre.estEnAttente() ? alertes.findByLocataireIdAndAccuseLeIsNullOrderByEmiseLeDescIdAsc(locataire, demande)
                    : alertes.findByLocataireIdOrderByEmiseLeDescIdAsc(locataire, demande);
        }
        List<UUID> installations = filtre.visibles().get().stream().map(InstallationRef::valeur).toList();
        return filtre.estEnAttente()
                ? alertes.findByLocataireIdAndInstallationIdInAndAccuseLeIsNullOrderByEmiseLeDescIdAsc(locataire, installations, demande)
                : alertes.findByLocataireIdAndInstallationIdInOrderByEmiseLeDescIdAsc(locataire, installations, demande);
    }
}

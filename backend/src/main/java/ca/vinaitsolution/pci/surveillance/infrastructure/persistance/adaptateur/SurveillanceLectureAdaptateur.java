package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasCandidatDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.DefinitionDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.SurveillancePersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class SurveillanceLectureAdaptateur implements SurveillanceLecture {

    private final DefinitionDepot definitions;
    private final CasCandidatDepot cas;
    private final PorteeLocataire portee;
    private final SurveillancePersistanceMappeur mappeur;

    public SurveillanceLectureAdaptateur(DefinitionDepot definitions, CasCandidatDepot cas, PorteeLocataire portee,
                                         SurveillancePersistanceMappeur mappeur) {
        this.definitions = definitions;
        this.cas = cas;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<DefinitionVue> definitions(LocataireId locataire) {
        portee.appliquer(locataire);
        return definitions.findFirst200ByLocataireIdOrderByCode(locataire.valeur()).stream().map(mappeur::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CasVue> cas(LocataireId locataire, Optional<Set<InstallationRef>> visibles, Pagination pagination) {
        portee.appliquer(locataire);
        if (visibles.filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        PageRequest demande = PageRequest.of(pagination.page() - 1, pagination.taille());
        org.springframework.data.domain.Page<CasVue> page = visibles
                .map(installations -> cas.findByLocataireIdAndInstallationIdInOrderByDetecteLeDescIdAsc(locataire.valeur(),
                        installations.stream().map(InstallationRef::valeur).toList(), demande))
                .orElseGet(() -> cas.findByLocataireIdOrderByDetecteLeDescIdAsc(locataire.valeur(), demande))
                .map(SurveillancePersistanceMappeur::cas);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }
}

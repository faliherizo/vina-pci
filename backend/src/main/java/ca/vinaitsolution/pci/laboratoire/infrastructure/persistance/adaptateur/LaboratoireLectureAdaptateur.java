package ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.adaptateur;

import java.util.List;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.depot.ResultatDepot;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.mappeur.LaboratoirePersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public class LaboratoireLectureAdaptateur implements LaboratoireLecture {

    private final ResultatDepot depot;
    private final PorteeLocataire portee;

    public LaboratoireLectureAdaptateur(ResultatDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResultatVue> resultats(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<ResultatVue> page = depot.findByLocataireIdAndPatientIdInOrderByRecuLeDescIdAsc(
                locataire.valeur(), dossiers.stream().map(PatientRef::valeur).toList(), PageRequest.of(pagination.page() - 1, pagination.taille()))
                .map(LaboratoirePersistanceMappeur::resultatVue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }
}

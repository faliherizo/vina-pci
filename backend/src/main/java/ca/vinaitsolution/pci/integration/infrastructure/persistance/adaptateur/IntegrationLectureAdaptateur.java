package ca.vinaitsolution.pci.integration.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.application.vue.ConnecteurVue;
import ca.vinaitsolution.pci.integration.application.vue.MessageVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.depot.ConnecteurDepot;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.depot.MessageEntrantDepot;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.mappeur.IntegrationPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class IntegrationLectureAdaptateur implements IntegrationLecture {

    private final ConnecteurDepot connecteurs;
    private final MessageEntrantDepot messages;
    private final PorteeLocataire portee;

    public IntegrationLectureAdaptateur(ConnecteurDepot connecteurs, MessageEntrantDepot messages, PorteeLocataire portee) {
        this.connecteurs = connecteurs;
        this.messages = messages;
        this.portee = portee;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<ConnecteurVue> connecteurs(LocataireId locataire) {
        portee.appliquer(locataire);
        return connecteurs.findFirst200ByLocataireIdOrderByCode(locataire.valeur()).stream()
                .map(IntegrationPersistanceMappeur::connecteurVue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageVue> exceptions(LocataireId locataire, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<MessageVue> page = messages.findByLocataireIdAndStatutOrderByRecuLeDescIdAsc(
                locataire.valeur(), StatutMessage.EXCEPTION.name(), PageRequest.of(pagination.page() - 1,
                        pagination.taille())).map(IntegrationPersistanceMappeur::messageVue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }
}

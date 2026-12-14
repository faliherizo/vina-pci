package ca.vinaitsolution.pci.locataire.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Tenants actifs pour les traitements planifiés (MT-08), lus dans la portée plateforme (ADR 0011). */
@Component
public class RepertoireLocatairesActifsAdaptateur implements RepertoireLocatairesActifs {

    private final LocataireDepot depot;
    private final PorteePlateforme portee;

    public RepertoireLocatairesActifsAdaptateur(LocataireDepot depot, PorteePlateforme portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<String> actifs(Pagination pagination) {
        portee.appliquer();
        org.springframework.data.domain.Page<UUID> actifs = depot.actifs(PageRequest.of(pagination.page() - 1, pagination.taille(),
                Sort.by("locataireId")));
        return new Page<>(actifs.map(UUID::toString).getContent(), pagination.page(), pagination.taille(), actifs.getTotalElements());
    }
}

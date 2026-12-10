package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** File des billets de tous les tenants (ADR 0060) : portée plateforme, tables du module {@code soutien} seulement. */
@Repository
public class BilletsPlateformeLectureAdaptateur implements BilletsPlateformeLecture {

    private final BilletDepot billets;
    private final LectureBilletsAdaptateur lecture;
    private final PorteePlateforme portee;

    public BilletsPlateformeLectureAdaptateur(BilletDepot billets, LectureBilletsAdaptateur lecture, PorteePlateforme portee) {
        this.billets = billets;
        this.lecture = lecture;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumeBilletVue> lister(CriteresBillets criteres, Pagination pagination, Instant maintenant) {
        portee.appliquer();
        var page = billets.file(criteres.priorite().map(Enum::name).orElse(""), criteres.statut().map(Enum::name).orElse(""),
                criteres.ouvertsSeulement(), PageRequest.of(pagination.page() - 1, pagination.taille()));
        return new Page<>(page.getContent().stream().map(billet -> SoutienPersistanceMappeur.resume(billet, maintenant)).toList(),
                pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BilletVue> lire(BilletId billet, Instant maintenant) {
        portee.appliquer();
        return billets.findById(billet.valeur()).map(trouve -> lecture.detail(trouve, maintenant));
    }

    @Override
    @Transactional(readOnly = true)
    public SyntheseBilletsVue synthese(Instant maintenant) {
        portee.appliquer();
        Map<String, Long> ouverts = new LinkedHashMap<>();
        for (Priorite priorite : Priorite.values()) {
            ouverts.put(priorite.name(), 0L);
        }
        billets.ouvertsParPriorite().forEach(compte -> ouverts.put(compte.priorite(), compte.nombre()));
        return new SyntheseBilletsVue(ouverts, billets.enRetard(maintenant));
    }
}

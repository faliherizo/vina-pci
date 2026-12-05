package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.DecisionCasDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.CasPersistanceMappeur;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.DefinitionDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.SurveillancePersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class SurveillanceLectureAdaptateur implements SurveillanceLecture {

    private final DefinitionDepot definitions;
    private final CasDepot cas;
    private final DecisionCasDepot decisions;
    private final PorteeLocataire portee;
    private final SurveillancePersistanceMappeur mappeur;

    /** Dépôts lus : cas et décisions. */
    public record DepotsCas(CasDepot cas, DecisionCasDepot decisions) {
    }

    public SurveillanceLectureAdaptateur(DefinitionDepot definitions, DepotsCas depots, PorteeLocataire portee,
                                         SurveillancePersistanceMappeur mappeur) {
        this.definitions = definitions;
        this.cas = depots.cas();
        this.decisions = depots.decisions();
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
    public Page<CasVue> cas(LocataireId locataire, FiltreCas filtre, Pagination pagination) {
        portee.appliquer(locataire);
        if (filtre.visibles().filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        org.springframework.data.domain.Page<CasVue> page = page(locataire.valeur(), filtre,
                PageRequest.of(pagination.page() - 1, pagination.taille())).map(CasPersistanceMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CasDetailVue> cas(LocataireId locataire, CasId id) {
        portee.appliquer(locataire);
        return cas.findByLocataireIdAndId(locataire.valeur(), id.valeur()).map(trouve -> new CasDetailVue(
                CasPersistanceMappeur.vue(trouve), decisions.findFirst200ByLocataireIdAndCasIdOrderByDecideLeAscIdAsc(
                        locataire.valeur(), id.valeur()).stream().map(CasPersistanceMappeur::decision).toList()));
    }

    private org.springframework.data.domain.Page<CasJpa> page(UUID locataire, FiltreCas filtre, PageRequest demande) {
        Optional<List<UUID>> installations = filtre.visibles()
                .map(visibles -> visibles.stream().map(InstallationRef::valeur).toList());
        Optional<List<UUID>> patient = filtre.dossiers().map(dossiers -> dossiers.stream().map(PatientRef::valeur).toList());
        if (filtre.acquisition().isPresent()) {
            return cas.findAll(parAcquisition(locataire, patient, installations, filtre.acquisition().get().name()),
                    demande.withSort(Sort.by(Sort.Order.desc("signaleLe"), Sort.Order.asc("id"))));
        }
        if (installations.isEmpty()) {
            return patient.map(choisi -> cas.findByLocataireIdAndPatientIdInOrderBySignaleLeDescIdAsc(locataire, choisi, demande))
                    .orElseGet(() -> cas.findByLocataireIdOrderBySignaleLeDescIdAsc(locataire, demande));
        }
        return patient.map(choisi -> cas.findByLocataireIdAndPatientIdInAndInstallationIdInOrderBySignaleLeDescIdAsc(locataire,
                        choisi, installations.get(), demande))
                .orElseGet(() -> cas.findByLocataireIdAndInstallationIdInOrderBySignaleLeDescIdAsc(locataire, installations.get(),
                        demande));
    }

    /** Registre filtré par acquisition (ST-17) : tenant, dossiers du patient et installations visibles facultatifs, acquisition demandée. */
    private static Specification<CasJpa> parAcquisition(UUID locataire, Optional<List<UUID>> patient, Optional<List<UUID>> installations,
                                                        String acquisition) {
        Specification<CasJpa> filtre = (cas, requete, criteres) -> criteres.and(criteres.equal(cas.get("locataireId"), locataire),
                criteres.equal(cas.get("acquisition"), acquisition));
        Specification<CasJpa> avecPatient = patient.<Specification<CasJpa>>map(choisi -> filtre.and((cas, requete, criteres) ->
                cas.get("patientId").in(choisi))).orElse(filtre);
        return installations.<Specification<CasJpa>>map(visibles -> avecPatient.and((cas, requete, criteres) ->
                cas.get("installationId").in(visibles))).orElse(avecPatient);
    }
}

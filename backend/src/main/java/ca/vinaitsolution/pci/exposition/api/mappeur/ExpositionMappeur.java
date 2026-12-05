package ca.vinaitsolution.pci.exposition.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.exposition.api.dto.CatalogueExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.dto.DenombrementDemande;
import ca.vinaitsolution.pci.exposition.api.dto.DenombrementReponse;
import ca.vinaitsolution.pci.exposition.api.dto.DenominateurReponse;
import ca.vinaitsolution.pci.exposition.api.dto.DenominateursReponse;
import ca.vinaitsolution.pci.exposition.api.dto.ExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.dto.ParametresExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.dto.ValeurExpositionReponse;
import ca.vinaitsolution.pci.exposition.application.vue.DenombrementVue;
import ca.vinaitsolution.pci.exposition.application.vue.DenominateursVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.application.vue.ParametresExpositionVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Vues du module exposition ⇄ DTO de l'API (ST-03 bis). */
public final class ExpositionMappeur {

    private ExpositionMappeur() {
    }

    public static PageReponse<ExpositionReponse> expositions(Page<ExpositionVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new ExpositionReponse(vue.id(), vue.patientId(), vue.lieu().typeId(),
                vue.lieu().installationId(), vue.periode().debut(), vue.periode().fin().orElse(null), vue.trace().provenance(),
                vue.trace().declarePar(), vue.trace().declareLe(), new ExpositionReponse.PrecisionsReponse(vue.precisions().chirurgienCode().orElse(null),
                vue.precisions().chirurgienNom().orElse(null), vue.precisions().typeChirurgie().orElse(null)))).toList(), page.page(), page.taille(),
                page.total(), page.totalPages());
    }

    /** Listes absentes : vides ; éléments nuls ignorés. */
    public static List<DenombrementVue> denombrements(List<DenombrementDemande> demandes) {
        return Optional.ofNullable(demandes).orElse(List.of()).stream().filter(Objects::nonNull)
                .map(demande -> new DenombrementVue(Optional.ofNullable(demande.typeId()), Optional.ofNullable(demande.mode()))).toList();
    }

    public static ParametresExpositionReponse parametres(ParametresExpositionVue vue) {
        return new ParametresExpositionReponse(vue.catalogueTypesId().orElse(null), vue.catalogues().stream()
                .map(catalogue -> new CatalogueExpositionReponse(catalogue.id(), catalogue.code(), catalogue.libelles())).toList(),
                valeurs(vue.types()), vue.denombrements().stream()
                        .map(denombrement -> new DenombrementReponse(denombrement.typeId(), denombrement.mode())).toList(),
                vue.chirurgiens().catalogueId().orElse(null), valeurs(vue.chirurgiens().valeurs()));
    }

    private static List<ValeurExpositionReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurExpositionReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }

    public static DenominateursReponse denominateurs(DenominateursVue vue) {
        return new DenominateursReponse(vue.installationId(), vue.debut(), vue.fin(), vue.patientsJours(), vue.valeurs().stream()
                .map(valeur -> new DenominateurReponse(valeur.typeId(), valeur.mode(), valeur.valeur())).toList());
    }
}

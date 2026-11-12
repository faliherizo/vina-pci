package ca.vinaitsolution.pci.surveillance.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.surveillance.api.dto.CasReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.CatalogueSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.CritereDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.CritereReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.DefinitionReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ParametresSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ValeurSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.VersionReponse;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.application.vue.ParametresSurveillanceVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class SurveillanceMappeur {

    private SurveillanceMappeur() {
    }

    /** Critères absents : liste vide, refusée par le domaine (1 à 10 critères). */
    public static List<CritereSaisiVue> criteres(List<CritereDemande> demandes) {
        return Objects.requireNonNullElse(demandes, List.<CritereDemande>of()).stream().map(demande -> new CritereSaisiVue(
                Objects.requireNonNullElse(demande.type(), ""), Objects.requireNonNullElse(demande.valeurs(), List.of()),
                Optional.ofNullable(demande.heures()))).toList();
    }

    public static DefinitionReponse definition(DefinitionVue vue) {
        return new DefinitionReponse(vue.id(), vue.code(), vue.libelles(), vue.programmeId(), vue.versions().stream()
                .map(version -> new VersionReponse(version.numero(), version.criteres().stream()
                        .map(critere -> new CritereReponse(critere.type(), critere.valeurs(), critere.heures().orElse(null))).toList(),
                        version.auteur(), version.effetDu().orElse(null), version.approbateur().orElse(null))).toList());
    }

    public static PageReponse<CasReponse> cas(Page<CasVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new CasReponse(vue.id(), vue.patientId(),
                vue.installationId().orElse(null), vue.origine().definitionId(), vue.origine().numeroVersion(),
                vue.origine().resultatId(), vue.detecteLe())).toList(), page.page(), page.taille(), page.total(), page.totalPages());
    }

    public static ParametresSurveillanceReponse parametres(ParametresSurveillanceVue vue) {
        return new ParametresSurveillanceReponse(vue.catalogueProgrammesId().orElse(null), vue.catalogues().stream()
                .map(catalogue -> new CatalogueSurveillanceReponse(catalogue.id(), catalogue.code(), catalogue.libelles())).toList(),
                valeurs(vue.valeurs().programmes()), valeurs(vue.valeurs().organismes()), valeurs(vue.valeurs().specimens()));
    }

    private static List<ValeurSurveillanceReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurSurveillanceReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }
}

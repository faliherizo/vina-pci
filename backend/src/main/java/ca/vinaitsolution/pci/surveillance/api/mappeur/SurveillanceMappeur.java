package ca.vinaitsolution.pci.surveillance.api.mappeur;

import ca.vinaitsolution.pci.surveillance.api.dto.CatalogueSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.CritereDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.CritereReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.DefinitionReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ParametresSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ReglesWorkflowDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.ValeurSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.VersionReponse;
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
                Optional.ofNullable(demande.heures()), Optional.ofNullable(demande.heuresRetrait()))).toList();
    }

    public static DefinitionReponse definition(DefinitionVue vue) {
        return new DefinitionReponse(vue.id(), vue.code(), vue.libelles(), vue.programmeId(), vue.versions().stream()
                .map(version -> new VersionReponse(version.numero(), version.criteres().stream()
                        .map(critere -> new CritereReponse(critere.type(), critere.valeurs(), critere.heures().orElse(null),
                                critere.heuresRetrait().orElse(null))).toList(),
                        version.auteur(), version.effetDu().orElse(null), version.approbateur().orElse(null))).toList());
    }

    public static ParametresSurveillanceReponse parametres(ParametresSurveillanceVue vue) {
        ParametresSurveillanceVue.WorkflowVue workflow = vue.workflow();
        return new ParametresSurveillanceReponse(vue.catalogueProgrammesId().orElse(null),
                new ParametresSurveillanceReponse.WorkflowReponse(workflow.catalogueEtatsId().orElse(null),
                        workflow.catalogueMotifsId().orElse(null), workflow.etatInitialId().orElse(null), workflow.transitions().stream()
                        .map(transition -> new ReglesWorkflowDemande.TransitionDemande(transition.departId(), transition.arriveeId()))
                        .toList()),
                vue.catalogues().stream().map(catalogue -> new CatalogueSurveillanceReponse(catalogue.id(), catalogue.code(),
                        catalogue.libelles())).toList(),
                new ParametresSurveillanceReponse.Valeurs(valeurs(vue.valeurs().programmes()),
                        valeurs(vue.valeurs().laboratoire().organismes()), valeurs(vue.valeurs().laboratoire().specimens()),
                        valeurs(vue.valeurs().workflow().etats()), valeurs(vue.valeurs().workflow().motifs()),
                        valeurs(vue.valeurs().expositions())));
    }

    private static List<ValeurSurveillanceReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurSurveillanceReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }
}

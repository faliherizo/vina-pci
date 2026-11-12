package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.UUID;

/**
 * {@code catalogueProgrammesId} nul tant que rien n'est désigné ; organismes et spécimens : catalogues du laboratoire ; états et
 * motifs : catalogues du workflow des cas (ST-02).
 */
public record ParametresSurveillanceReponse(UUID catalogueProgrammesId, WorkflowReponse workflow,
                                            List<CatalogueSurveillanceReponse> catalogues, Valeurs valeurs) {

    public record Valeurs(List<ValeurSurveillanceReponse> programmes, List<ValeurSurveillanceReponse> organismes,
                          List<ValeurSurveillanceReponse> specimens, List<ValeurSurveillanceReponse> etats,
                          List<ValeurSurveillanceReponse> motifs, List<ValeurSurveillanceReponse> expositions) {
    }

    /** Catalogues désignés et règles ; {@code etatInitialId} nul : workflow non configuré. */
    public record WorkflowReponse(UUID catalogueEtatsId, UUID catalogueMotifsId, UUID etatInitialId,
                                  List<ReglesWorkflowDemande.TransitionDemande> transitions) {
    }
}

package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.UUID;

/** {@code catalogueProgrammesId} absent (null) tant que rien n'est désigné ; organismes et spécimens : catalogues du laboratoire. */
public record ParametresSurveillanceReponse(UUID catalogueProgrammesId, List<CatalogueSurveillanceReponse> catalogues,
                                            List<ValeurSurveillanceReponse> programmes,
                                            List<ValeurSurveillanceReponse> organismes,
                                            List<ValeurSurveillanceReponse> specimens) {
}

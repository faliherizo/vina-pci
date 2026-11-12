package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Fiche d'une éclosion (CA-4) : cas de la ligne du temps, courbe épidémique ; aucun nom. */
public record EclosionDetailReponse(EclosionReponse eclosion, String ouvertePar, Instant ouverteLe, List<UUID> mesures,
                                    List<CasRattacheReponse> cas, String clotureePar, Instant clotureeLe,
                                    List<PointCourbeReponse> courbe, int version) {
}

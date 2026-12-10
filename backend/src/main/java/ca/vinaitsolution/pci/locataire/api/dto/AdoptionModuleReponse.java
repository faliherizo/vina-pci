package ca.vinaitsolution.pci.locataire.api.dto;

import java.util.List;

/** Module dans la vue d'ensemble (ST-65, CA-1) : socle, modules requis et requérants, tenants où il est actif. */
public record AdoptionModuleReponse(String code, boolean estSocle, List<String> dependances, List<String> dependants,
                                    long locatairesActifs) {
}

package ca.vinaitsolution.pci.soutien.api.dto;

/**
 * Signalement d'un problème (ST-68, CA-1). La capture, facultative, arrive en Base64 avec son type annoncé ; les deux
 * consentements de l'ADR 0060 sont exigés côté serveur.
 */
public record SignalementDemande(String titre, String description, String priorite, String ecran, String capture,
                                 String typeCapture, boolean consentementEnvoi, boolean attestationCapture) {

    @Override
    public String toString() {
        return "SignalementDemande[" + priorite + "]";
    }
}

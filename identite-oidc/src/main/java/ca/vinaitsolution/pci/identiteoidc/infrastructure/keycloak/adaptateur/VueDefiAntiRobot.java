package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.FonctionEmpreinte;

/**
 * Ce que le gabarit {@code login.ftl} du thème « pci » affiche du défi (accesseurs JavaBean lus par FreeMarker).
 * La borne est rendue en texte : FreeMarker formaterait un nombre selon la langue (« 100 000 »).
 */
public final class VueDefiAntiRobot {

    private final DefiAntiRobot defi;

    public VueDefiAntiRobot(DefiAntiRobot defi) {
        this.defi = defi;
    }

    public String getAlgorithme() {
        return FonctionEmpreinte.SHA_256;
    }

    public String getSel() {
        return defi.sel();
    }

    public String getEmpreinte() {
        return defi.empreinte();
    }

    public String getBorne() {
        return Integer.toString(defi.borne());
    }
}

package ca.vinaitsolution.pci.evenement.api.mappeur;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.evenement.api.dto.RapportEvenementsReponse;
import ca.vinaitsolution.pci.evenement.application.vue.RapportEvenementsVue;

import java.util.List;

/** Vue du rapport des événements (ST-19) → réponse de l'API. */
public final class RapportEvenementsMappeur {

    private RapportEvenementsMappeur() {
    }

    public static RapportEvenementsReponse reponse(RapportEvenementsVue vue) {
        return new RapportEvenementsReponse(vue.total(), vue.repartition().stream().map(compte -> new RapportEvenementsReponse.Compte(
                compte.valeur().orElse(null), compte.nombre())).toList(), vue.detail().elements().stream().map(ligne -> new RapportEvenementsReponse.Ligne(
                ligne.evenement(), ligne.patientId(), ligne.installationId(), ligne.moment(), ligne.valeur().orElse(null))).toList(),
                vue.detail().page(), vue.detail().taille(), vue.detail().totalPages());
    }

    /** Installation hors de la portée de l'utilisateur : rapport vide. */
    public static RapportEvenementsReponse vide(Pagination pagination) {
        return new RapportEvenementsReponse(0, List.of(), List.of(), pagination.page(), pagination.taille(), 0);
    }
}

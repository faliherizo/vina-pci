package ca.vinaitsolution.pci.alerte.api.mappeur;

import ca.vinaitsolution.pci.alerte.api.dto.AlerteReponse;
import ca.vinaitsolution.pci.alerte.api.dto.CatalogueAlerteReponse;
import ca.vinaitsolution.pci.alerte.api.dto.ParametresAlerteReponse;
import ca.vinaitsolution.pci.alerte.api.dto.OriginePortageReponse;
import ca.vinaitsolution.pci.alerte.api.dto.PortageReponse;
import ca.vinaitsolution.pci.alerte.api.dto.ValeurAlerteReponse;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.ParametresAlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;

/** Vues du module alerte ⇄ DTO de l'API (ST-05). */
public final class AlerteMappeur {

    private AlerteMappeur() {
    }

    public static PageReponse<AlerteReponse> alertes(Page<AlerteVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new AlerteReponse(vue.id(), vue.origine().portageId(),
                vue.origine().patientId(), vue.origine().agentId(), vue.mouvement().installationId(), vue.mouvement().nature(),
                vue.mouvement().moment(), vue.emiseLe(), vue.accuse().map(AlerteVue.Accuse::auteur).orElse(null),
                vue.accuse().map(AlerteVue.Accuse::le).orElse(null))).toList(), page.page(), page.taille(), page.total(),
                page.totalPages());
    }

    public static PageReponse<PortageReponse> portages(Page<PortageVue> page) {
        return new PageReponse<>(page.elements().stream().map(vue -> new PortageReponse(vue.id(), vue.patientId(), vue.agentId(), vue.debut(),
                vue.casId().orElse(null), vue.declaration().auteur(), vue.declaration().le(),
                vue.levee().map(PortageVue.Levee::fin).orElse(null), vue.levee().map(PortageVue.Levee::motifId).orElse(null),
                vue.origine().map(AlerteMappeur::origine).orElse(null)))
                .toList(), page.page(), page.taille(), page.total(), page.totalPages());
    }

    private static OriginePortageReponse origine(PortageVue.Origine origine) {
        return new OriginePortageReponse(origine.notes().orElse(null), origine.prelevementLe().orElse(null),
                origine.resultat().orElse(null));
    }

    public static ParametresAlerteReponse parametres(ParametresAlerteVue vue) {
        return new ParametresAlerteReponse(vue.catalogueAgentsId().orElse(null), vue.catalogueMotifsFinId().orElse(null),
                vue.catalogues().stream().map(catalogue -> new CatalogueAlerteReponse(catalogue.id(), catalogue.code(),
                        catalogue.libelles())).toList(), valeurs(vue.valeurs().agents()), valeurs(vue.valeurs().motifsFin()));
    }

    private static List<ValeurAlerteReponse> valeurs(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().map(valeur -> new ValeurAlerteReponse(valeur.id(), valeur.code(), valeur.libelles(),
                valeur.estEnVigueur())).toList();
    }
}

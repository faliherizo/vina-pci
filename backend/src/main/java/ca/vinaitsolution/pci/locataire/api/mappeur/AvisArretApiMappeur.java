package ca.vinaitsolution.pci.locataire.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.api.dto.ArretEnVigueurReponse;
import ca.vinaitsolution.pci.locataire.api.dto.AvisArretDemande;
import ca.vinaitsolution.pci.locataire.api.dto.AvisArretReponse;
import ca.vinaitsolution.pci.locataire.application.commande.PublierAvisArretCommande;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;

/** Avis d'arrêt (ST-41) : demande → commande, vues → réponses. */
public final class AvisArretApiMappeur {

    private AvisArretApiMappeur() {
    }

    public static PublierAvisArretCommande commande(AvisArretDemande demande) {
        return new PublierAvisArretCommande(demande.debut(), demande.fin(), demande.messageFr(), demande.messageEn(),
                Boolean.TRUE.equals(demande.tousLesLocataires()), demande.locataires());
    }

    public static PageReponse<AvisArretReponse> page(Page<AvisArretVue> page) {
        return new PageReponse<>(page.elements().stream().map(AvisArretApiMappeur::reponse).toList(), page.page(), page.taille(),
                page.total(), page.totalPages());
    }

    public static AvisArretReponse reponse(AvisArretVue vue) {
        return new AvisArretReponse(vue.id(), vue.periode().debut(), vue.periode().fin(), vue.message().francais(),
                vue.message().anglais(), vue.cible().estTousLesLocataires(), vue.cible().locataires(), vue.publieLe(),
                vue.retireLe().orElse(null));
    }

    public static ArretEnVigueurReponse reponse(ArretEnVigueurVue vue) {
        return new ArretEnVigueurReponse(vue.id(), vue.debut(), vue.fin(), vue.messageFr(), vue.messageEn());
    }
}

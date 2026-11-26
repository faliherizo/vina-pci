package ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.application.vue.FournisseurIdentiteVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.FournisseurIdentite;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AdressesFournisseur;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ClientOidc;
import ca.vinaitsolution.pci.locataire.domaine.valeur.RevendicationSujet;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.enregistrement.FournisseurIdentiteEnregistrement;

/** Document JSONB ⇄ agrégat et vues du fournisseur d'identité. */
public final class FournisseurIdentiteMappeur {

    private FournisseurIdentiteMappeur() {
    }

    public static FournisseurIdentiteEnregistrement document(FournisseurIdentite fournisseur) {
        return new FournisseurIdentiteEnregistrement(fournisseur.adresses().emetteur(), fournisseur.adresses().cles(),
                fournisseur.client().clientId(), fournisseur.client().audience(), fournisseur.client().etendue(),
                fournisseur.reglage().revendication().valeur(), fournisseur.reglage().estActif(),
                fournisseur.reglage().estVisibleAuChoix());
    }

    public static FournisseurIdentite domaine(LocataireId locataire, FournisseurIdentiteEnregistrement document) {
        return new FournisseurIdentite(locataire, new AdressesFournisseur(document.emetteur(), document.adresseCles()),
                new ClientOidc(document.clientId(), document.audience(), document.etendue()),
                new FournisseurIdentite.Reglage(new RevendicationSujet(document.revendicationSujet()), document.estActif(),
                        document.estVisibleAuChoix()));
    }

    public static FournisseurIdentiteVue vue(LocataireId locataire, FournisseurIdentiteEnregistrement document) {
        return new FournisseurIdentiteVue(locataire, document.emetteur(), document.clientId(), document.audience(),
                document.adresseCles(), document.revendicationSujet(), document.etendue());
    }

    public static OrganisationVue organisation(String code, String nom, FournisseurIdentiteEnregistrement document) {
        return new OrganisationVue(code, nom, document.emetteur(), document.clientId(), document.etendue());
    }
}

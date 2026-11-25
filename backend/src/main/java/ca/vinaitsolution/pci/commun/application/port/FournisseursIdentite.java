package ca.vinaitsolution.pci.commun.application.port;

import ca.vinaitsolution.pci.commun.application.vue.FournisseurIdentiteVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Fournisseurs d'identité des tenants (module locataire, MT-12 a) ; un émetteur n'appartient qu'à un tenant. */
public interface FournisseursIdentite {

    /** Fournisseur <b>actif</b> de cet émetteur, sinon vide : un émetteur inconnu ou désactivé n'authentifie personne. */
    Optional<FournisseurIdentiteVue> actifParEmetteur(String emetteur);

    /** Fournisseur du tenant, s'il en a un d'actif. */
    Optional<FournisseurIdentiteVue> actifDuLocataire(LocataireId locataire);
}

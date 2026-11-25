package ca.vinaitsolution.pci.locataire.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AdressesFournisseur;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ClientOidc;
import ca.vinaitsolution.pci.locataire.domaine.valeur.RevendicationSujet;

import java.util.Objects;

/** Fournisseur d'identité d'un tenant (MT-12 a, règle 1) : un seul par tenant, remplacé d'un bloc. */
public record FournisseurIdentite(LocataireId locataire, AdressesFournisseur adresses, ClientOidc client, Reglage reglage) {

    public FournisseurIdentite {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(adresses, "adresses");
        Objects.requireNonNull(client, "client");
        Objects.requireNonNull(reglage, "reglage");
    }

    /** Revendication du sujet et état. */
    public record Reglage(RevendicationSujet revendication, boolean estActif) {

        public Reglage {
            Objects.requireNonNull(revendication, "revendication");
        }
    }
}

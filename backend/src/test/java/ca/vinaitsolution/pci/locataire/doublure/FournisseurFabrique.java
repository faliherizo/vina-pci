package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.FournisseurIdentite;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AdressesFournisseur;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ClientOidc;
import ca.vinaitsolution.pci.locataire.domaine.valeur.RevendicationSujet;

public final class FournisseurFabrique {

    private FournisseurFabrique() {
    }

    public static FournisseurIdentite actif(LocataireId locataire, String emetteur) {
        return fournisseur(locataire, emetteur, true);
    }

    public static FournisseurIdentite fournisseur(LocataireId locataire, String emetteur, boolean estActif) {
        return new FournisseurIdentite(locataire, new AdressesFournisseur(emetteur, emetteur + "/cles"),
                new ClientOidc("client", "api", "api://x/acces"), new FournisseurIdentite.Reglage(new RevendicationSujet("oid"), estActif));
    }
}

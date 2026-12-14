package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.extraction.application.commande.RenouvelerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.CompteOdbcIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;

/** Remplace le mot de passe d'un compte ODBC actif du tenant (ST-74) : l'ancien cesse aussitôt de valoir. Journalisé (MT-05). */
public class RenouvelerCompteOdbcGestionnaire {

    private final ComptesOdbc comptes;
    private final ComptesOdbcLecture lecture;
    private final GenerateurCompteOdbc generateur;

    public RenouvelerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture, GenerateurCompteOdbc generateur) {
        this.comptes = comptes;
        this.lecture = lecture;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "extraction.compte-odbc.renouveler", objet = "nom")
    public CompteOdbcEmisVue traiter(RenouvelerCompteOdbcCommande commande) {
        if (lecture.actif(commande.locataire(), commande.nom()).isEmpty()) {
            throw new CompteOdbcIntrouvable();
        }
        MotDePasseOdbc motDePasse = generateur.motDePasse();
        comptes.renouveler(commande.locataire(), commande.nom(), motDePasse);
        return new CompteOdbcEmisVue(commande.nom().valeur(), motDePasse.valeur());
    }
}

package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.extraction.application.commande.CreerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

/**
 * Crée un compte ODBC du tenant (ST-74, ADR 0064) : nom et mot de passe tirés au hasard, mot de passe remis une seule fois ; au plus
 * {@value PlafondComptesOdbcAtteint#MAXIMUM} comptes actifs ; mode offert par l'installation (ST-77, CA-3). Journalisé au journal de configuration (MT-05), sans le mot de passe.
 */
public class CreerCompteOdbcGestionnaire {

    private final ComptesOdbc comptes;
    private final ComptesOdbcLecture lecture;
    private final GenerateurCompteOdbc generateur;
    private final ModesComptesOdbc modes;

    public CreerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture, GenerateurCompteOdbc generateur,
                                       ModesComptesOdbc modes) {
        this.comptes = comptes;
        this.lecture = lecture;
        this.generateur = generateur;
        this.modes = modes;
    }

    @ModificationConfiguration(domaine = "extraction.compte-odbc.creer")
    public CompteOdbcEmisVue traiter(CreerCompteOdbcCommande commande) {
        LibelleCle libelle = new LibelleCle(commande.libelle().orElse(null));
        modes.exiger(ModeCompteOdbc.MOT_DE_PASSE);
        if (lecture.actifs(commande.locataire()).size() >= PlafondComptesOdbcAtteint.MAXIMUM) {
            throw new PlafondComptesOdbcAtteint();
        }
        NomCompteOdbc nom = generateur.nom();
        MotDePasseOdbc motDePasse = generateur.motDePasse();
        comptes.creer(commande.locataire(), new CompteOdbc(nom, libelle, commande.auteur()), motDePasse);
        return new CompteOdbcEmisVue(nom.valeur(), motDePasse.valeur());
    }
}

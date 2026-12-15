package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.extraction.application.commande.RattacherIdentiteEntraCommande;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcRattacheVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.IdentiteEntra;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;

/**
 * Rattache une identité Entra ID existante comme compte ODBC du tenant (ST-77, ADR 0064) : l'analyste se connecte avec son propre
 * compte, sa MFA et l'accès conditionnel de l'organisme. Identité et libellé validés avant tout appel à la base ; mode offert par
 * l'installation ; même plafond que les comptes à mot de passe. Journalisé au journal de configuration (MT-05).
 */
public class RattacherIdentiteEntraGestionnaire {

    private final IdentitesEntraOdbc identites;
    private final ComptesOdbcLecture lecture;
    private final ModesComptesOdbc modes;

    public RattacherIdentiteEntraGestionnaire(IdentitesEntraOdbc identites, ComptesOdbcLecture lecture, ModesComptesOdbc modes) {
        this.identites = identites;
        this.lecture = lecture;
        this.modes = modes;
    }

    @ModificationConfiguration(domaine = "extraction.compte-odbc.rattacher")
    public CompteOdbcRattacheVue traiter(RattacherIdentiteEntraCommande commande) {
        IdentiteEntra identite = new IdentiteEntra(commande.identite().orElse(null));
        LibelleCle libelle = new LibelleCle(commande.libelle().orElse(null));
        modes.exiger(ModeCompteOdbc.ENTRA);
        if (lecture.actifs(commande.locataire()).size() >= PlafondComptesOdbcAtteint.MAXIMUM) {
            throw new PlafondComptesOdbcAtteint();
        }
        identites.rattacher(commande.locataire(), new CompteOdbc(identite.nom(), libelle, commande.auteur()));
        return new CompteOdbcRattacheVue(identite.valeur());
    }
}

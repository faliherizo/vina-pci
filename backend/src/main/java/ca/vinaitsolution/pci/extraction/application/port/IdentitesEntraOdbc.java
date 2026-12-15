package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;

/**
 * Rattachement d'une identité Entra ID existante comme compte ODBC du tenant (ST-77, ADR 0064) : la base crée l'utilisateur
 * {@code FROM EXTERNAL PROVIDER}, membre du seul rôle de lecture des rapports. Aucun secret ne transite par la plateforme. Une
 * implémentation par moteur : seul Azure SQL connaît Entra ID.
 */
public interface IdentitesEntraOdbc {

    /**
     * @throws ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee si l'identité a déjà un compte dans la base
     * @throws ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraIntrouvable si Entra ID ne la résout pas
     * @throws ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert si le moteur ne connaît pas Entra ID
     */
    void rattacher(LocataireId locataire, CompteOdbc compte);
}

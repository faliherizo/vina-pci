package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.doublure.LocataireFabrique;

/** Inscrit un tenant actif au registre SQL Server par la console (aucun accès direct aux tables). */
final class InscriptionSqlServer {

    private InscriptionSqlServer() {
    }

    static LocataireId inscrire(LocataireRepository registre) {
        Locataire locataire = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        registre.ajouter(locataire);
        return locataire.id();
    }
}

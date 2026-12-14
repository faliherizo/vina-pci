package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

import java.util.List;
import java.util.Optional;

/** Comptes ODBC actifs du tenant (ST-74), du plus ancien au plus récent ; au plus le plafond du tenant, donc sans pagination. */
public interface ComptesOdbcLecture {

    /** Borné par le plafond du tenant ; l'adaptateur borne aussi sa requête. */
    @ReferentielBorne
    List<CompteOdbcVue> actifs(LocataireId locataire);

    Optional<CompteOdbcVue> actif(LocataireId locataire, NomCompteOdbc nom);
}

package ca.vinaitsolution.pci.configuration.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.domaine.entite.TableauDeBord;

import java.util.Optional;

/** Tableau de bord du tenant : une composition par tenant, remplacée à chaque définition. */
public interface TableauDeBordRepository {

    Optional<TableauDeBord> charger(LocataireId locataire);

    void enregistrer(TableauDeBord tableau);
}

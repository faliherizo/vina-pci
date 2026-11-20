package ca.vinaitsolution.pci.analytique.domaine.port;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Optional;

/** Calendrier financier du tenant (ST-16 b) : exercices nommés, enregistrés par création ou remplacement ; rien ne se supprime. */
public interface ExerciceFinancierRepository {

    /** Exercices au plus, par tenant (un siècle de calendrier). */
    int MAXIMUM = 100;

    void enregistrer(ExerciceFinancier exercice);

    Optional<ExerciceFinancier> charger(LocataireId locataire, ExerciceId exercice);

    Optional<ExerciceFinancier> parNom(LocataireId locataire, NomExercice nom);

    /** Exercices du tenant, du plus récent au plus ancien, au plus {@link #MAXIMUM}. */
    List<ExerciceFinancier> lister(LocataireId locataire);
}

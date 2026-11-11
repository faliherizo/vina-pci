package ca.vinaitsolution.pci.referentiel.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;

import java.util.Optional;

public interface CorrespondanceRepository {

    /** @throws ca.vinaitsolution.pci.referentiel.domaine.exception.CollisionCorrespondance si une correspondance est déjà en vigueur pour la même origine */
    void ajouter(Correspondance correspondance);

    /** Enregistre la fermeture de {@code fermee} et l'ajout de {@code remplacante} ensemble (tout ou rien). */
    void remplacer(Correspondance fermee, Correspondance remplacante);

    Optional<Correspondance> charger(LocataireId locataire, CorrespondanceId id);
}

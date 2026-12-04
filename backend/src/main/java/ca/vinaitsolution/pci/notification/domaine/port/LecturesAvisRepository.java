package ca.vinaitsolution.pci.notification.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;

import java.time.Instant;

/** Lectures des avis, propres à chaque lecteur (ST-32, R-3) ; marquer deux fois le même avis est sans effet. */
public interface LecturesAvisRepository {

    void marquerLu(LocataireId locataire, Acteur lecteur, AvisId avis, Instant le);

    /** Repère de lecture : tout avis émis jusqu'à ce moment est lu pour ce lecteur. */
    void toutMarquerLu(LocataireId locataire, Acteur lecteur, Instant le);
}

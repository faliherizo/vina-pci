package ca.vinaitsolution.pci.notification.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Destinataires;

/** Destinataires du tenant : une désignation par tenant, aucune par défaut. */
public interface DestinatairesRepository {

    Destinataires charger(LocataireId locataire);

    void enregistrer(Destinataires destinataires);
}

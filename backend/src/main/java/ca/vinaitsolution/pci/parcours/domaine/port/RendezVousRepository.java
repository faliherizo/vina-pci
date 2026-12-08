package ca.vinaitsolution.pci.parcours.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;

import java.util.Optional;

/** Sauvegarde des rendez-vous reçus (ST-51), dans la portée du tenant. */
public interface RendezVousRepository {

    /** Le rendez-vous de cette référence source dans le tenant, s'il a déjà été reçu. */
    Optional<RendezVous> parReference(LocataireId locataire, ReferenceRendezVous reference);

    void ajouter(RendezVous rendezVous);

    void mettreAJour(RendezVous rendezVous);
}

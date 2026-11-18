package ca.vinaitsolution.pci.identite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.util.Optional;

public interface UtilisateurRepository {

    /** @throws ca.vinaitsolution.pci.identite.domaine.exception.SujetDejaInscrit si le sujet est déjà inscrit dans le tenant */
    void ajouter(Utilisateur utilisateur);

    void mettreAJour(Utilisateur utilisateur);

    Optional<Utilisateur> charger(LocataireId locataire, UtilisateurId id);

    /** Utilisateurs actifs du tenant : ses licences nommées utilisées (MT-10 b). */
    long compterActifs(LocataireId locataire);
}

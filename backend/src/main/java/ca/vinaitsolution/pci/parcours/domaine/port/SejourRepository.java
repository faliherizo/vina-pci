package ca.vinaitsolution.pci.parcours.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;

import java.util.Optional;

public interface SejourRepository {

    /** @throws ca.vinaitsolution.pci.parcours.domaine.exception.SejourDejaExistant si le numéro de visite existe déjà dans l'installation */
    void ajouter(Sejour sejour);

    void mettreAJour(Sejour sejour);

    Optional<Sejour> parNumero(LocataireId locataire, InstallationRef installation, NumeroVisite numero);
}

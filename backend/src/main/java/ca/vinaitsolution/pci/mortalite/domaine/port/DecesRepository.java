package ca.vinaitsolution.pci.mortalite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;

import java.util.Optional;

/** Décès du tenant ; rien ne se supprime (EF-018). */
public interface DecesRepository {

    void ajouter(Deces deces);

    Optional<Deces> charger(LocataireId locataire, DecesId deces);

    /** Le décès actif du patient, s'il en est un (H-2). */
    Optional<Deces> actif(LocataireId locataire, PatientRef patient);

    void mettreAJour(Deces deces);
}

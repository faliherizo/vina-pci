package ca.vinaitsolution.pci.alerte.domaine.port;

import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PortageRepository {

    void ajouter(Portage portage);

    Optional<Portage> charger(LocataireId locataire, PortageId portage);

    void mettreAJour(Portage portage);

    /** Conserve l'origine d'un portage repris (ST-54) ; un portage absent du tenant est introuvable. */
    void annoter(LocataireId locataire, PortageId portage, OriginePortage origine);

    /** Portages du patient actifs ce jour (règle 2) ; un patient n'en porte qu'une poignée. */
    List<Portage> actifsLe(LocataireId locataire, PatientRef patient, LocalDate jour);
}

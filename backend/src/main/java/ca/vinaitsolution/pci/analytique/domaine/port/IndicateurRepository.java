package ca.vinaitsolution.pci.analytique.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;

import java.util.List;
import java.util.Optional;

public interface IndicateurRepository {

    /** Au plus {@value #MAXIMUM} indicateurs par tenant (référentiel borné). */
    int MAXIMUM = 200;

    /** Ajoute un indicateur ; un code déjà utilisé lève {@code CodeDejaUtilise}, même en course. */
    void ajouter(Indicateur indicateur);

    Optional<Indicateur> charger(LocataireId locataire, IndicateurId indicateur);

    void mettreAJour(Indicateur indicateur);

    boolean codeUtilise(LocataireId locataire, CodeIndicateur code);

    /** Indicateurs du tenant par code, au plus {@link #MAXIMUM}. */
    List<Indicateur> lister(LocataireId locataire);
}

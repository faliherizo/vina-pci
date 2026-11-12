package ca.vinaitsolution.pci.eclosion.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;

import java.util.Optional;
import java.util.Set;

public interface EclosionRepository {

    /** Ajoute une éclosion ; un numéro déjà utilisé lève {@code NumeroDejaUtilise}, même en course. */
    void ajouter(Eclosion eclosion);

    Optional<Eclosion> charger(LocataireId locataire, EclosionId eclosion);

    /** Enregistre une modification ; une écriture concurrente lève {@code EclosionModifieeEntreTemps}. */
    void mettreAJour(Eclosion eclosion);

    boolean numeroUtilise(LocataireId locataire, NumeroEclosion numero);

    /** Parmi ces cas, ceux rattachés à une éclosion du tenant (signal : CA-1). */
    Set<CasRef> rattaches(LocataireId locataire, Set<CasRef> cas);
}

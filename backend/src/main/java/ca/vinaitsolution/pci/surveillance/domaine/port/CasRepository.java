package ca.vinaitsolution.pci.surveillance.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.util.Optional;

/** Cas de surveillance et leurs décisions (ajout seul). */
public interface CasRepository {

    void ajouter(Cas cas);

    /** Un cas existe-t-il déjà pour ce résultat et cette définition (ST-03, règle 9 : au plus un) ? */
    boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat);

    /**
     * Un cas du patient, du programme et du début donnés existe-t-il déjà dans le tenant, quelle que soit son origine (ST-49 :
     * doublon d'une reprise relancée) ?
     */
    boolean existe(LocataireId locataire, PatientRef patient, ValeurRef programme, LocalDate debut);

    Optional<Cas> charger(LocataireId locataire, CasId cas);

    /**
     * Enregistre le cas corrigé ou décidé et, s'il y en a une, sa décision, dans une même transaction. La version stockée doit
     * précéder d'une unité celle du cas : sinon une autre écriture est passée entre-temps (CA-4).
     *
     * @throws ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee si la version stockée a changé
     */
    void mettreAJour(Cas cas, Optional<DecisionCas> decision);
}

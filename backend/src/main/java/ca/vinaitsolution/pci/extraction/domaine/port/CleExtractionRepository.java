package ca.vinaitsolution.pci.extraction.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;

import java.time.Instant;
import java.util.Optional;

/** Clés d'extraction du tenant ; une clé révoquée est conservée (traçabilité, B.9.1). */
public interface CleExtractionRepository {

    void ajouter(CleExtraction cle);

    Optional<CleExtraction> charger(LocataireId locataire, CleExtractionId cle);

    /**
     * Consigne la dernière utilisation d'une clé encore active, sans jamais toucher à sa révocation : faux si la clé est absente ou
     * a été révoquée entre-temps (une utilisation concurrente n'annule pas une révocation).
     */
    boolean consignerUtilisation(CleExtraction cle);

    /** Enregistre la révocation d'une clé qui ne l'était pas encore : faux si elle est absente ou déjà révoquée (révocations concurrentes). */
    boolean revoquer(CleExtraction cle);

    /** Nombre de clés de la personne ni révoquées ni échues à cet instant. */
    long activesDe(LocataireId locataire, Acteur proprietaire, Instant maintenant);
}

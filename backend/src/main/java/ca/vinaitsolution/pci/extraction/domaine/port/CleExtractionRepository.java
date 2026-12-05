package ca.vinaitsolution.pci.extraction.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;

import java.util.Optional;

/** Clés d'extraction du tenant ; une clé révoquée est conservée (traçabilité, B.9.1). */
public interface CleExtractionRepository {

    void ajouter(CleExtraction cle);

    Optional<CleExtraction> charger(LocataireId locataire, CleExtractionId cle);

    /** Enregistre la révocation et la dernière utilisation ; refuse une clé absente. */
    void mettreAJour(CleExtraction cle);
}

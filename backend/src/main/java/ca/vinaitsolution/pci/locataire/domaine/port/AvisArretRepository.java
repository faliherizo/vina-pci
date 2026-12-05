package ca.vinaitsolution.pci.locataire.domaine.port;

import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;

import java.util.Optional;

/** Avis d'arrêt planifié (ST-41) : données de l'éditeur, écrites en portée plateforme (ADR 0011, ADR 0020). */
public interface AvisArretRepository {

    void ajouter(AvisArret avis);

    /** Seule la date de retrait évolue : le contenu d'un avis publié ne change pas ; un avis absent lève {@code AvisArretIntrouvable}. */
    void mettreAJour(AvisArret avis);

    Optional<AvisArret> charger(AvisArretId id);
}

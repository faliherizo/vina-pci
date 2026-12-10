package ca.vinaitsolution.pci.soutien.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;

import java.util.Optional;

/** Billets d'un tenant, dans sa portée (RLS) : signalement et réponses du demandeur. */
public interface BilletRepository {

    void ajouter(Billet billet, Optional<CaptureChiffree> capture);

    Optional<Billet> charger(LocataireId locataire, BilletId id);

    /** Enregistre le suivi et ajoute les messages nouveaux ; le signalement et les messages existants ne changent jamais. */
    void enregistrer(Billet billet);
}

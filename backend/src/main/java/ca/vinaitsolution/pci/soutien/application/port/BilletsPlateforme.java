package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

import java.util.Optional;

/**
 * Billets traités par le soutien de l'éditeur, en portée plateforme (ADR 0060) : tous les tenants, tables du module seulement.
 * Port d'application (et non du domaine) parce qu'il déroge, sous contrôle ArchUnit, à la règle « tout port reçoit le tenant ».
 */
@RegistrePlateforme
public interface BilletsPlateforme {

    Optional<Billet> charger(BilletId id);

    /** Enregistre le suivi et ajoute les messages nouveaux ; le signalement et les messages existants ne changent jamais. */
    void enregistrer(Billet billet);
}

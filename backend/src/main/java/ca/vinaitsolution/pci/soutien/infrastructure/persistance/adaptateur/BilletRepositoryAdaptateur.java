package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.CaptureBilletJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Billets du tenant (Spring Data JPA, ADR 0009), dans sa portée (RLS) ; rien ne se supprime. */
@Repository
public class BilletRepositoryAdaptateur implements BilletRepository {

    private final EcritureBilletsAdaptateur ecriture;
    private final BilletDepot billets;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public BilletRepositoryAdaptateur(EcritureBilletsAdaptateur ecriture, BilletDepot billets, EntityManager entites,
                                      PorteeLocataire portee) {
        this.ecriture = ecriture;
        this.billets = billets;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Billet billet, Optional<CaptureChiffree> capture) {
        LocataireId locataire = billet.signalement().locataire();
        portee.appliquer(locataire);
        ecriture.ajouter(billet);
        entites.flush();
        capture.ifPresent(image -> entites.persist(new CaptureBilletJpa(locataire, billet.id(), image)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Billet> charger(LocataireId locataire, BilletId id) {
        portee.appliquer(locataire);
        return ecriture.charger(billets.findByLocataireIdAndId(locataire.valeur(), id.valeur()));
    }

    @Override
    @Transactional
    public void enregistrer(Billet billet) {
        portee.appliquer(billet.signalement().locataire());
        ecriture.enregistrer(billet);
    }
}

package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Billets traités par le soutien de l'éditeur (ADR 0060) : portée plateforme, tables du module {@code soutien} seulement. */
@Repository
public class BilletsPlateformeAdaptateur implements BilletsPlateforme {

    private final EcritureBilletsAdaptateur ecriture;
    private final BilletDepot billets;
    private final PorteePlateforme portee;

    public BilletsPlateformeAdaptateur(EcritureBilletsAdaptateur ecriture, BilletDepot billets, PorteePlateforme portee) {
        this.ecriture = ecriture;
        this.billets = billets;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Billet> charger(BilletId id) {
        portee.appliquer();
        return ecriture.charger(billets.findById(id.valeur()));
    }

    @Override
    @Transactional
    public void enregistrer(Billet billet) {
        portee.appliquer();
        ecriture.enregistrer(billet);
    }
}

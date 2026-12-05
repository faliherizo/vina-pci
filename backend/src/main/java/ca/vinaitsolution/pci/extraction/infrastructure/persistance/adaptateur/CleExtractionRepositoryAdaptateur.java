package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot.CleExtractionDepot;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CleExtractionJpa;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.mappeur.CleExtractionPersistanceMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** Clés d'extraction du tenant (ST-45), toujours dans la portée du tenant (RLS). */
@Repository
public class CleExtractionRepositoryAdaptateur implements CleExtractionRepository {

    private final CleExtractionDepot depot;
    private final PorteeLocataire portee;

    public CleExtractionRepositoryAdaptateur(CleExtractionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(CleExtraction cle) {
        portee.appliquer(cle.emission().locataire());
        depot.save(CleExtractionPersistanceMappeur.ligne(cle));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CleExtraction> charger(LocataireId locataire, CleExtractionId cle) {
        portee.appliquer(locataire);
        return depot.findById(new CleExtractionJpa.Cle(locataire.valeur(), cle.valeur())).map(CleExtractionPersistanceMappeur::cle);
    }

    @Override
    @Transactional
    public boolean consignerUtilisation(CleExtraction cle) {
        LocataireId locataire = cle.emission().locataire();
        portee.appliquer(locataire);
        return depot.consignerUtilisation(locataire.valeur(), cle.id().valeur(), cle.usage().derniereUtilisation().orElseThrow()) == 1;
    }

    @Override
    @Transactional
    public boolean revoquer(CleExtraction cle) {
        LocataireId locataire = cle.emission().locataire();
        portee.appliquer(locataire);
        return depot.revoquer(locataire.valeur(), cle.id().valeur(), cle.usage().revoqueeLe().orElseThrow()) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public long activesDe(LocataireId locataire, Acteur proprietaire, Instant maintenant) {
        portee.appliquer(locataire);
        return depot.actives(locataire.valeur(), proprietaire.sujet(), maintenant);
    }
}

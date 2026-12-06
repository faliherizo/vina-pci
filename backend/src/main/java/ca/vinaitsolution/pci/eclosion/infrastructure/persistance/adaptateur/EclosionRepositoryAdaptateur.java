package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionModifieeEntreTemps;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot.EclosionDepot;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.EclosionJpa;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.mappeur.EclosionPersistanceMappeur;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Éclosions du tenant (Spring Data JPA, ADR 0009) ; rien ne se supprime (EF-018). */
@Repository
public class EclosionRepositoryAdaptateur implements EclosionRepository {

    private final EclosionDepot depot;
    private final PorteeLocataire portee;

    public EclosionRepositoryAdaptateur(EclosionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    /** Écriture immédiate : un numéro pris entre la vérification et l'insertion répond 409, pas 500. */
    @Override
    @Transactional
    public void ajouter(Eclosion eclosion) {
        portee.appliquer(eclosion.locataire());
        try {
            depot.saveAndFlush(new EclosionJpa(eclosion));
        } catch (DataIntegrityViolationException doublon) {
            throw new NumeroDejaUtilise();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Eclosion> charger(LocataireId locataire, EclosionId eclosion) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), eclosion.valeur()).map(EclosionPersistanceMappeur::eclosion);
    }

    /** Ligne verrouillée, puis version comparée : une seule de deux écritures concurrentes passe. */
    @Override
    @Transactional
    public void mettreAJour(Eclosion eclosion) {
        portee.appliquer(eclosion.locataire());
        EclosionJpa stockee = depot.findForUpdateByLocataireIdAndId(eclosion.locataire().valeur(), eclosion.id().valeur())
                .orElseThrow(EclosionIntrouvable::new);
        if (stockee.version() != eclosion.versionLue()) {
            throw new EclosionModifieeEntreTemps();
        }
        stockee.appliquer(eclosion);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean numeroUtilise(LocataireId locataire, NumeroEclosion numero) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndNumero(locataire.valeur(), numero.valeur());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, NumeroEclosion numero, LocalDate debut) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndNumeroAndDebut(locataire.valeur(), numero.valeur(), debut);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<CasRef> rattaches(LocataireId locataire, Set<CasRef> cas) {
        portee.appliquer(locataire);
        if (cas.isEmpty()) {
            return Set.of();
        }
        return depot.rattaches(locataire.valeur(), cas.stream().map(CasRef::valeur).toList()).stream().map(CasRef::new)
                .collect(Collectors.toUnmodifiableSet());
    }
}

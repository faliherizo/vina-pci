package ca.vinaitsolution.pci.analytique.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot.IndicateurDepot;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.mappeur.AnalytiquePersistanceMappeur;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Indicateurs du tenant (Spring Data JPA, ADR 0009) ; rien ne se supprime (EF-018). */
@Repository
public class IndicateurRepositoryAdaptateur implements IndicateurRepository {

    private final IndicateurDepot depot;
    private final PorteeLocataire portee;
    private final AnalytiquePersistanceMappeur mappeur;

    public IndicateurRepositoryAdaptateur(IndicateurDepot depot, PorteeLocataire portee, AnalytiquePersistanceMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    /** Écriture immédiate : un code pris entre la vérification et l'insertion répond 409, pas 500. */
    @Override
    @Transactional
    public void ajouter(Indicateur indicateur) {
        portee.appliquer(indicateur.locataire());
        try {
            depot.saveAndFlush(mappeur.versJpa(indicateur));
        } catch (DataIntegrityViolationException doublon) {
            throw new CodeDejaUtilise();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Indicateur> charger(LocataireId locataire, IndicateurId indicateur) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), indicateur.valeur()).map(mappeur::indicateur);
    }

    @Override
    @Transactional
    public void mettreAJour(Indicateur indicateur) {
        portee.appliquer(indicateur.locataire());
        depot.findByLocataireIdAndId(indicateur.locataire().valeur(), indicateur.id().valeur()).orElseThrow(IndicateurIntrouvable::new)
                .appliquer(mappeur.revision(indicateur));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean codeUtilise(LocataireId locataire, CodeIndicateur code) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndCode(locataire.valeur(), code.valeur());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Indicateur> lister(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdOrderByCodeAsc(locataire.valeur(), PageRequest.of(0, MAXIMUM)).stream().map(mappeur::indicateur).toList();
    }
}

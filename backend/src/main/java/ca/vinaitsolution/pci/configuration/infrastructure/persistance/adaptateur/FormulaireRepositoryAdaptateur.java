package ca.vinaitsolution.pci.configuration.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.configuration.domaine.entite.Formulaire;
import ca.vinaitsolution.pci.configuration.domaine.exception.CodeFormulaireDejaUtilise;
import ca.vinaitsolution.pci.configuration.domaine.exception.FormulaireIntrouvable;
import ca.vinaitsolution.pci.configuration.domaine.port.FormulaireRepository;
import ca.vinaitsolution.pci.configuration.domaine.valeur.FormulaireId;
import ca.vinaitsolution.pci.configuration.infrastructure.persistance.depot.FormulaireDepot;
import ca.vinaitsolution.pci.configuration.infrastructure.persistance.mappeur.FormulairePersistanceMappeur;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Formulaires sur Spring Data JPA (ADR 0009) ; un code pris entre la vérification et l'insertion répond 409, pas 500. */
@Repository
public class FormulaireRepositoryAdaptateur implements FormulaireRepository {

    private final FormulaireDepot depot;
    private final PorteeLocataire portee;
    private final FormulairePersistanceMappeur mappeur;

    public FormulaireRepositoryAdaptateur(FormulaireDepot depot, PorteeLocataire portee, FormulairePersistanceMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional
    public void ajouter(Formulaire formulaire) {
        portee.appliquer(formulaire.locataire());
        try {
            depot.saveAndFlush(mappeur.versJpa(formulaire));
        } catch (DataIntegrityViolationException doublon) {
            throw new CodeFormulaireDejaUtilise();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Formulaire> charger(LocataireId locataire, FormulaireId formulaire) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), formulaire.valeur()).map(jpa -> mappeur.formulaire(locataire, jpa));
    }

    @Override
    @Transactional
    public void mettreAJour(Formulaire formulaire) {
        portee.appliquer(formulaire.locataire());
        depot.findByLocataireIdAndId(formulaire.locataire().valeur(), formulaire.id().valeur()).orElseThrow(FormulaireIntrouvable::new)
                .reviser(mappeur.versions(formulaire));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Formulaire> lister(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdOrderByCodeAsc(locataire.valeur(), PageRequest.of(0, MAXIMUM)).stream()
                .map(jpa -> mappeur.formulaire(locataire, jpa)).toList();
    }
}

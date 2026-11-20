package ca.vinaitsolution.pci.analytique.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.exception.NomExerciceDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot.ExerciceFinancierDepot;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.mappeur.ExercicePersistanceMappeur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Calendrier financier du tenant (Spring Data JPA, ADR 0009) : création ou remplacement des périodes ; rien ne se supprime. */
@Repository
public class ExerciceFinancierRepositoryAdaptateur implements ExerciceFinancierRepository {

    private final ExerciceFinancierDepot depot;
    private final PorteeLocataire portee;
    private final ExercicePersistanceMappeur mappeur;

    public ExerciceFinancierRepositoryAdaptateur(ExerciceFinancierDepot depot, PorteeLocataire portee, ExercicePersistanceMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    /** Écriture immédiate : un nom pris entre la lecture et l'insertion répond 409, pas 500. */
    @Override
    @Transactional
    public void enregistrer(ExerciceFinancier exercice) {
        portee.appliquer(exercice.locataire());
        try {
            depot.findByLocataireIdAndId(exercice.locataire().valeur(), exercice.id().valeur()).ifPresentOrElse(
                    existant -> existant.redefinir(mappeur.periodes(exercice)), () -> depot.saveAndFlush(mappeur.versJpa(exercice)));
        } catch (DataIntegrityViolationException doublon) {
            throw new NomExerciceDejaUtilise();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExerciceFinancier> charger(LocataireId locataire, ExerciceId exercice) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), exercice.valeur()).map(mappeur::exercice);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExerciceFinancier> parNom(LocataireId locataire, NomExercice nom) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndNom(locataire.valeur(), nom.valeur()).map(mappeur::exercice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExerciceFinancier> lister(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdOrderByNomDesc(locataire.valeur(), PageRequest.of(0, MAXIMUM)).stream().map(mappeur::exercice).toList();
    }
}

package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.referentiel.domaine.entite.TypeIdentifiant;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CodeTypeIdentifiantDejaUtilise;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.TypeIdentifiantDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.enregistrement.TypeIdentifiantEnregistrement;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.TypeIdentifiantJpaMappeur;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.TypeIdentifiantPersistanceMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Chaque lecture filtre explicitement sur le tenant ; la RLS le garantit en second rideau (ADR 0004). */
@Repository
public class TypeIdentifiantRepositoryAdaptateur implements TypeIdentifiantRepository {

    private final TypeIdentifiantDepot depot;
    private final PorteeLocataire portee;
    private final TypeIdentifiantJpaMappeur mappeur;

    public TypeIdentifiantRepositoryAdaptateur(TypeIdentifiantDepot depot, PorteeLocataire portee, TypeIdentifiantJpaMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional
    public void ajouter(TypeIdentifiant type) {
        portee.appliquer(type.locataire());
        try {
            depot.saveAndFlush(mappeur.jpa(TypeIdentifiantPersistanceMappeur.enregistrement(type)));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, CodeTypeIdentifiantDejaUtilise::new);
        }
    }

    @Override
    @Transactional
    public void mettreAJour(TypeIdentifiant type) {
        portee.appliquer(type.locataire());
        TypeIdentifiantEnregistrement ligne = TypeIdentifiantPersistanceMappeur.enregistrement(type);
        depot.findById(new CatalogueJpa.Cle(ligne.locataireId(), ligne.id()))
                .ifPresent(existant -> existant.activer(ligne.estActif(), ligne.justificationActivation()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeIdentifiant> charger(LocataireId locataire, TypeIdentifiantId id) {
        portee.appliquer(locataire);
        return depot.findById(new CatalogueJpa.Cle(locataire.valeur(), id.valeur()))
                .map(mappeur::enregistrement).map(TypeIdentifiantPersistanceMappeur::agregat);
    }
}

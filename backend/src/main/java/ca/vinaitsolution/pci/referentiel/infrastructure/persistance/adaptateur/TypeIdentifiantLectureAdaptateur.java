package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.TypeIdentifiantDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.TypeIdentifiantJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.TypeIdentifiantJpaMappeur;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.TypeIdentifiantVueMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Projections des types d'identifiant, bornées à {@link ReferentielBorne#MAXIMUM} par la requête elle-même. */
@Repository
public class TypeIdentifiantLectureAdaptateur implements TypeIdentifiantLecture {

    private final TypeIdentifiantDepot depot;
    private final PorteeLocataire portee;
    private final TypeIdentifiantJpaMappeur mappeur;

    public TypeIdentifiantLectureAdaptateur(TypeIdentifiantDepot depot, PorteeLocataire portee, TypeIdentifiantJpaMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<TypeIdentifiantVue> lister(LocataireId locataire, boolean actifsSeulement) {
        portee.appliquer(locataire);
        Limit borne = Limit.of(ReferentielBorne.MAXIMUM);
        List<TypeIdentifiantJpa> types = actifsSeulement
                ? depot.findByLocataireIdAndEstActifTrueOrderByCodeAsc(locataire.valeur(), borne)
                : depot.findByLocataireIdOrderByCodeAsc(locataire.valeur(), borne);
        return types.stream().map(this::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeIdentifiantVue> parCode(LocataireId locataire, String code) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndCode(locataire.valeur(), code).map(this::vue);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeIdentifiantVue> parIdentifiant(LocataireId locataire, TypeIdentifiantId id) {
        portee.appliquer(locataire);
        return depot.findById(new CatalogueJpa.Cle(locataire.valeur(), id.valeur())).map(this::vue);
    }

    private TypeIdentifiantVue vue(TypeIdentifiantJpa type) {
        return TypeIdentifiantVueMappeur.vue(mappeur.enregistrement(type));
    }
}

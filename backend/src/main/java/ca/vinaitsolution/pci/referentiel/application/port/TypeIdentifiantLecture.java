package ca.vinaitsolution.pci.referentiel.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;

import java.util.List;
import java.util.Optional;

/** Projection des types d'identifiant du tenant. */
public interface TypeIdentifiantLecture {

    @ReferentielBorne
    List<TypeIdentifiantVue> lister(LocataireId locataire, boolean actifsSeulement);

    Optional<TypeIdentifiantVue> parCode(LocataireId locataire, String code);

    Optional<TypeIdentifiantVue> parIdentifiant(LocataireId locataire, TypeIdentifiantId id);
}

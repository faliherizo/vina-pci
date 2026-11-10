package ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.requete.ListerTypesIdentifiantRequete;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;

import java.util.List;

public class ListerTypesIdentifiantGestionnaire {

    private final TypeIdentifiantLecture types;

    public ListerTypesIdentifiantGestionnaire(TypeIdentifiantLecture types) {
        this.types = types;
    }

    @ReferentielBorne
    public List<TypeIdentifiantVue> traiter(ListerTypesIdentifiantRequete requete) {
        return types.lister(requete.locataire(), requete.actifsSeulement());
    }
}

package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.util.Optional;
import java.util.stream.Collectors;

/** Faits d'un résultat, complétés par le séjour (admission, installation) lu par le port publié du parcours. */
public class FaitsResultatGestionnaire {

    private final RepertoireSejours sejours;

    public FaitsResultatGestionnaire(RepertoireSejours sejours) {
        this.sejours = sejours;
    }

    public Optional<SejourRefVue> sejour(LocataireId locataire, ResultatHistoriqueVue resultat) {
        return resultat.sejour().flatMap(id -> sejours.parId(locataire, id.toString()));
    }

    public FaitsResultat faits(ResultatHistoriqueVue resultat, Optional<SejourRefVue> sejour) {
        return new FaitsResultat(new ResultatRef(resultat.resultat()), new ValeurRef(resultat.typeSpecimen()),
                resultat.organismes().stream().map(ValeurRef::new).collect(Collectors.toSet()), resultat.preleveLe(),
                sejour.map(SejourRefVue::admisLe));
    }
}

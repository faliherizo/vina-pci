package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ExpositionFait;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Faits d'un résultat, complétés par le séjour (admission, installation) lu par le port publié du parcours et par les
 * expositions du patient lues par le port publié du module exposition (ST-03 bis).
 */
public class FaitsResultatGestionnaire {

    private final RepertoireSejours sejours;
    private final RepertoireExpositions expositions;

    public FaitsResultatGestionnaire(RepertoireSejours sejours, RepertoireExpositions expositions) {
        this.sejours = sejours;
        this.expositions = expositions;
    }

    public Optional<SejourRefVue> sejour(LocataireId locataire, ResultatHistoriqueVue resultat) {
        return resultat.sejour().flatMap(id -> sejours.parId(locataire, id.toString()));
    }

    /** Faits soumis aux critères, expositions du patient commencées avant le prélèvement comprises (ST-03 bis). */
    public FaitsResultat faits(LocataireId locataire, ResultatHistoriqueVue resultat, Optional<SejourRefVue> sejour) {
        return new FaitsResultat(new ResultatRef(resultat.resultat()), new ValeurRef(resultat.typeSpecimen()),
                resultat.organismes().stream().map(ValeurRef::new).collect(Collectors.toSet()), resultat.preleveLe(),
                sejour.map(SejourRefVue::admisLe), expositions.commenceesAvant(locataire, resultat.patient().toString(),
                resultat.preleveLe()).stream().map(exposition -> new ExpositionFait(new ValeurRef(exposition.type()),
                exposition.debut(), exposition.fin())).toList());
    }
}

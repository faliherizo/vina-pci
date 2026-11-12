package ca.vinaitsolution.pci.evenement.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.evenement.application.requete.ListerFormulairesSaisieRequete;
import ca.vinaitsolution.pci.evenement.application.vue.FormulaireSaisieVue;
import ca.vinaitsolution.pci.evenement.application.vue.OptionVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.stream.Collectors;

/** Formulaires publiés proposés à la saisie, avec les valeurs **en vigueur** de leurs champs de liste (MT-06 b, règle 4). */
public class ListerFormulairesSaisieGestionnaire {

    private final RepertoireFormulaires formulaires;
    private final ValeursCatalogue catalogues;

    public ListerFormulairesSaisieGestionnaire(RepertoireFormulaires formulaires, ValeursCatalogue catalogues) {
        this.formulaires = formulaires;
        this.catalogues = catalogues;
    }

    @ReferentielBorne
    public List<FormulaireSaisieVue> traiter(ListerFormulairesSaisieRequete requete) {
        return formulaires.publies(requete.locataire()).stream().map(formulaire -> saisie(requete.locataire(), formulaire)).toList();
    }

    private FormulaireSaisieVue saisie(LocataireId locataire, FormulairePublieVue formulaire) {
        return new FormulaireSaisieVue(formulaire, formulaire.champs().stream().filter(champ -> champ.catalogue().isPresent())
                .collect(Collectors.toMap(champ -> champ.code(), champ -> catalogues.valeurs(locataire, champ.catalogue().orElseThrow().toString())
                        .stream().filter(ValeurCatalogueVue::estEnVigueur).map(valeur -> new OptionVue(valeur.id(), valeur.code(), valeur.libelles()))
                        .toList())));
    }
}

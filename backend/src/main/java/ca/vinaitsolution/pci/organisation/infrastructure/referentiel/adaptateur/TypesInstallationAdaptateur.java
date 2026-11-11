package ca.vinaitsolution.pci.organisation.infrastructure.referentiel.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.TypesInstallation;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Couche anticorruption vers le module referentiel : le type d'installation est une valeur du catalogue dont le code est le
 * contrat {@value #CATALOGUE} (MT-04, décision de la story) ; les valeurs restent des données du tenant.
 */
@Component
public class TypesInstallationAdaptateur implements TypesInstallation {

    static final String CATALOGUE = "type-installation";

    private final ValeursCatalogue valeurs;

    public TypesInstallationAdaptateur(ValeursCatalogue valeurs) {
        this.valeurs = valeurs;
    }

    @Override
    @ReferentielBorne
    public List<TypeInstallationVue> types(LocataireId locataire) {
        return valeurs.valeurs(locataire, CATALOGUE).stream()
                .map(valeur -> new TypeInstallationVue(valeur.id(), valeur.code(), valeur.libelles(), valeur.estEnVigueur()))
                .toList();
    }
}

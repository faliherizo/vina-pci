package ca.vinaitsolution.pci.laboratoire.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Implémente le port publié depuis les paramètres du laboratoire du tenant. */
@Component
public class CataloguesLaboratoireAdaptateur implements CataloguesLaboratoire {

    private final ParametresLaboratoireRepository parametres;

    public CataloguesLaboratoireAdaptateur(ParametresLaboratoireRepository parametres) {
        this.parametres = parametres;
    }

    @Override
    public Optional<String> catalogueOrganismes(LocataireId locataire) {
        return parametres.charger(locataire).designation().organismes().map(catalogue -> catalogue.valeur().toString());
    }

    @Override
    public Optional<String> catalogueSpecimens(LocataireId locataire) {
        return parametres.charger(locataire).designation().specimens().map(catalogue -> catalogue.valeur().toString());
    }
}

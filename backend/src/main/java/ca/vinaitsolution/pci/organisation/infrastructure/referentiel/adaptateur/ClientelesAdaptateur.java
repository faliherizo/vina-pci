package ca.vinaitsolution.pci.organisation.infrastructure.referentiel.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.CataloguesReferentiel;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Clientèles = valeurs du catalogue que le tenant a désigné dans ses paramètres (ST-36 b) ; aucun nom de catalogue n'est connu du
 * logiciel. Sans désignation, aucune clientèle n'est proposée.
 */
@Component
public class ClientelesAdaptateur implements Clienteles {

    private final ParametresOrganisationRepository parametres;
    private final CataloguesReferentiel catalogues;

    public ClientelesAdaptateur(ParametresOrganisationRepository parametres, CataloguesReferentiel catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @Override
    @ReferentielBorne
    public List<ClienteleVue> clienteles(LocataireId locataire) {
        return parametres.charger(locataire).catalogueClienteles()
                .map(catalogue -> catalogues.valeurs(locataire, catalogue).stream()
                        .map(valeur -> new ClienteleVue(valeur.id(), valeur.code(), valeur.libelles(), valeur.estEnVigueur())).toList())
                .orElse(List.of());
    }
}

package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.CataloguesReferentiel;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.vue.CatalogueDisponibleVue;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;
import ca.vinaitsolution.pci.organisation.domaine.entite.ParametresOrganisation;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CatalogueTypesId;
import ca.vinaitsolution.pci.organisation.infrastructure.referentiel.adaptateur.ClientelesAdaptateur;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Contrat des clientèles contre l'adaptateur de l'organisation (paramètres en mémoire, catalogues du référentiel fixés). */
class ClientelesAdaptateurTest implements ClientelesContrat {

    private final ParametresOrganisationMemoire parametres = new ParametresOrganisationMemoire();
    private final Map<UUID, List<TypeInstallationVue>> valeurs = new HashMap<>();
    private final CataloguesReferentiel catalogues = new CataloguesReferentiel() {
        @Override
        public List<CatalogueDisponibleVue> catalogues(LocataireId locataire) {
            return List.of();
        }

        @Override
        public Optional<CatalogueDisponibleVue> catalogue(LocataireId locataire, CatalogueTypesId catalogue) {
            return Optional.empty();
        }

        @Override
        public List<TypeInstallationVue> valeurs(LocataireId locataire, CatalogueTypesId catalogue) {
            return valeurs.getOrDefault(catalogue.valeur(), List.of());
        }
    };

    @Override
    public Clienteles clienteles() {
        return new ClientelesAdaptateur(parametres, catalogues);
    }

    @Override
    public void designer(LocataireId locataire, List<ClienteleVue> clienteles) {
        UUID catalogue = UUID.randomUUID();
        valeurs.put(catalogue, clienteles.stream().map(clientele -> new TypeInstallationVue(clientele.id(), clientele.code(),
                clientele.libelles(), clientele.estEnVigueur())).toList());
        ParametresOrganisation designes = ParametresOrganisation.initiaux(locataire);
        designes.designerCatalogueClienteles(Optional.of(new CatalogueTypesId(catalogue)));
        parametres.enregistrer(designes);
    }
}

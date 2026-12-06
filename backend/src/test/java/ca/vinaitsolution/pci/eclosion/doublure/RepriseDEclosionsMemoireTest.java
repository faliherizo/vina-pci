package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.ReprendreEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ReprendreEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Contrat de la reprise des éclosions contre le cas d'utilisation sur doublures en mémoire (ST-50). */
class RepriseDEclosionsMemoireTest implements RepriseDEclosionsContrat {

    private final EclosionMemoire memoire = new EclosionMemoire();
    private final Map<LocataireId, VoisinsSurveillanceFixes> cataloguesParTenant = new HashMap<>();
    private final Map<LocataireId, VoisinsCasFixes> installationsParTenant = new HashMap<>();
    private final ReprendreEclosionGestionnaire gestionnaire = new ReprendreEclosionGestionnaire(memoire, memoire,
            new ReprendreEclosionGestionnaire.Voisins(new CataloguesSepares(), new InstallationsSeparees()),
            new ReprendreEclosionGestionnaire.Outils(UUID::randomUUID, horloge()));

    /** Catalogues et correspondances propres à chaque tenant, comme le référentiel réel sous la RLS. */
    private final class CataloguesSepares implements ValeursCatalogue {

        private VoisinsSurveillanceFixes du(LocataireId locataire) {
            return cataloguesParTenant.getOrDefault(locataire, new VoisinsSurveillanceFixes());
        }

        @Override
        public List<CatalogueVue> catalogues(LocataireId locataire) {
            return du(locataire).catalogues(locataire);
        }

        @Override
        public Optional<CatalogueVue> catalogue(LocataireId locataire, String catalogueId) {
            return du(locataire).catalogue(locataire, catalogueId);
        }

        @Override
        public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String catalogueId) {
            return du(locataire).valeurs(locataire, catalogueId);
        }

        @Override
        public Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, String catalogueId, String systemeSource, String codeSource) {
            return du(locataire).resoudre(locataire, catalogueId, systemeSource, codeSource);
        }
    }

    /** Installations propres à chaque tenant, comme le répertoire réel sous la RLS. */
    private final class InstallationsSeparees implements RepertoireInstallations {

        private VoisinsCasFixes du(LocataireId locataire) {
            return installationsParTenant.getOrDefault(locataire, new VoisinsCasFixes());
        }

        @Override
        public Optional<InstallationVue> installation(LocataireId locataire, String installationId) {
            return du(locataire).installation(locataire, installationId);
        }

        @Override
        public Optional<InstallationVue> installationDeCode(LocataireId locataire, String code) {
            return du(locataire).installationDeCode(locataire, code);
        }

        @Override
        public Optional<UniteVue> unite(LocataireId locataire, String installationId, String codeUnite) {
            return Optional.empty();
        }
    }

    static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-12-05T15:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-05");
            }
        };
    }

    @Override
    public RepriseDEclosions reprise() {
        return (locataire, eclosion) -> gestionnaire.traiter(new ReprendreEclosionCommande(locataire, eclosion));
    }

    @Override
    public Tenant preparer() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
        cataloguesParTenant.put(locataire, catalogues);
        memoire.enregistrer(new ParametresEclosion(locataire, new ParametresEclosion.Designation(catalogue(catalogues, "categorie", CATEGORIE),
                catalogue(catalogues, "agent", AGENT), catalogue(catalogues, "mesure", MESURE), Optional.empty()),
                ParametresEclosion.initiaux(locataire).regles()));
        VoisinsCasFixes installations = new VoisinsCasFixes();
        installations.installation(UUID.randomUUID(), OUVERTE, LocalDate.parse("2020-01-01"), Optional.empty());
        installations.installation(UUID.randomUUID(), FERMEE, LocalDate.parse("2020-01-01"), Optional.of(LocalDate.parse("2021-01-01")));
        String propre = RepriseDEclosionsContrat.codePropre();
        installations.installation(UUID.randomUUID(), propre, LocalDate.parse("2020-01-01"), Optional.empty());
        installationsParTenant.put(locataire, installations);
        return new Tenant(locataire, propre);
    }

    /** Catalogue désigné du tenant, d'une valeur et de sa correspondance depuis le système source du contrat. */
    private static Optional<CatalogueRef> catalogue(VoisinsSurveillanceFixes catalogues, String code, String codeSource) {
        UUID catalogue = catalogues.catalogue(code);
        catalogues.correspondance(catalogue, SYSTEME, codeSource, UUID.randomUUID());
        return Optional.of(new CatalogueRef(catalogue));
    }

    @Override
    public long nombre(Tenant tenant) {
        return memoire.eclosions().stream().filter(eclosion -> eclosion.locataire().equals(tenant.locataire())).count();
    }
}

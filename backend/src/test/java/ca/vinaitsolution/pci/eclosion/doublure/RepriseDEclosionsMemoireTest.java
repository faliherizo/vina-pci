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
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Contrat de la reprise des éclosions contre le cas d'utilisation sur doublures en mémoire (ST-50). */
class RepriseDEclosionsMemoireTest implements RepriseDEclosionsContrat {

    private final EclosionMemoire memoire = new EclosionMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final Map<LocataireId, VoisinsCasFixes> installationsParTenant = new HashMap<>();
    private final ReprendreEclosionGestionnaire gestionnaire = new ReprendreEclosionGestionnaire(memoire, memoire,
            new ReprendreEclosionGestionnaire.Voisins(catalogues, new InstallationsSeparees()),
            new ReprendreEclosionGestionnaire.Outils(UUID::randomUUID, horloge()));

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
        memoire.enregistrer(new ParametresEclosion(locataire, new ParametresEclosion.Designation(catalogue("categorie", CATEGORIE),
                catalogue("agent", AGENT), catalogue("mesure", MESURE), Optional.empty()),
                ParametresEclosion.initiaux(locataire).regles()));
        VoisinsCasFixes installations = new VoisinsCasFixes();
        installations.installation(UUID.randomUUID(), OUVERTE, LocalDate.parse("2020-01-01"), Optional.empty());
        installations.installation(UUID.randomUUID(), FERMEE, LocalDate.parse("2020-01-01"), Optional.of(LocalDate.parse("2021-01-01")));
        String propre = RepriseDEclosionsContrat.codePropre();
        installations.installation(UUID.randomUUID(), propre, LocalDate.parse("2020-01-01"), Optional.empty());
        installationsParTenant.put(locataire, installations);
        return new Tenant(locataire, propre);
    }

    /** Catalogue désigné d'une valeur et sa correspondance depuis le système source du contrat. */
    private Optional<CatalogueRef> catalogue(String code, String codeSource) {
        UUID catalogue = catalogues.catalogue(code);
        catalogues.correspondance(catalogue, SYSTEME, codeSource, UUID.randomUUID());
        return Optional.of(new CatalogueRef(catalogue));
    }

    @Override
    public long nombre(Tenant tenant) {
        return memoire.eclosions().stream().filter(eclosion -> eclosion.locataire().equals(tenant.locataire())).count();
    }
}

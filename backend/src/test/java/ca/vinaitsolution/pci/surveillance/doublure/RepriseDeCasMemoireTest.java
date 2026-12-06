package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.surveillance.application.commande.ReprendreCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ContexteCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ReprendreCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Contrat de la reprise des cas contre le cas d'utilisation sur doublures en mémoire (ST-49). */
class RepriseDeCasMemoireTest implements RepriseDeCasContrat {

    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final Map<LocataireId, VoisinsCasFixes> voisinsParTenant = new HashMap<>();
    private final TenantsSepares tenants = new TenantsSepares();
    private final ReprendreCasGestionnaire gestionnaire = new ReprendreCasGestionnaire(
            new ContexteCasGestionnaire(memoire, tenants, tenants, tenants), memoire,
            new ReprendreCasGestionnaire.Voisins(catalogues, tenants),
            new ReprendreCasGestionnaire.Outils(UUID::randomUUID, horloge(), new AcquisitionCasGestionnaire(memoire, catalogues)));

    /** Patients et installations propres à chaque tenant, comme les répertoires réels sous la RLS. */
    private final class TenantsSepares implements RepertoirePatients, RepertoireInstallations, PorteeUtilisateur {

        private VoisinsCasFixes du(LocataireId locataire) {
            return voisinsParTenant.getOrDefault(locataire, new VoisinsCasFixes());
        }

        @Override
        public boolean existe(LocataireId locataire, String patientId) {
            return du(locataire).existe(locataire, patientId);
        }

        @Override
        public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
            return List.of();
        }

        @Override
        public String inscrire(LocataireId locataire, PatientSourceVue patient) {
            throw new UnsupportedOperationException("hors du contrat de reprise");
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

        @Override
        public Optional<Set<UUID>> installationsAutorisees(String permission) {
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
    public RepriseDeCas reprise() {
        return (locataire, cas) -> gestionnaire.traiter(new ReprendreCasCommande(locataire, cas));
    }

    @Override
    public Tenant preparer() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID programmes = catalogues.catalogue("programme");
        UUID etats = catalogues.catalogue("etat-cas");
        catalogues.correspondance(programmes, SYSTEME, PROGRAMME, UUID.randomUUID());
        catalogues.correspondance(etats, SYSTEME, ETAT, UUID.randomUUID());
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(locataire);
        parametres.designer(Optional.of(new CatalogueRef(programmes)));
        parametres.configurer(parametres.workflow().avecCatalogues(Optional.of(new CatalogueRef(etats)), Optional.empty()));
        memoire.enregistrer(parametres);
        VoisinsCasFixes voisins = new VoisinsCasFixes();
        voisins.installation(UUID.randomUUID(), OUVERTE, LocalDate.parse("2020-01-01"), Optional.empty());
        voisins.installation(UUID.randomUUID(), FERMEE, LocalDate.parse("2020-01-01"), Optional.of(LocalDate.parse("2021-01-01")));
        UUID patient = UUID.randomUUID();
        voisins.patient(patient);
        voisinsParTenant.put(locataire, voisins);
        return new Tenant(locataire, patient);
    }

    @Override
    public long nombre(Tenant tenant) {
        return memoire.cas().stream().filter(cas -> cas.locataire().equals(tenant.locataire())
                && cas.identite().patient().valeur().equals(tenant.patient())).count();
    }
}

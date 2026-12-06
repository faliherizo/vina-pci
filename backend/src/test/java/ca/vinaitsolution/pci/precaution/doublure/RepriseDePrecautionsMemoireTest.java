package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.precaution.application.commande.ReprendrePrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ReprendrePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Contrat de la reprise des précautions contre le cas d'utilisation sur doublures en mémoire (ST-48). */
class RepriseDePrecautionsMemoireTest implements RepriseDePrecautionsContrat {

    private final PrecautionMemoire memoire = new PrecautionMemoire();
    private final VoisinsPrecautionFixes voisins = new VoisinsPrecautionFixes();
    private final Map<LocataireId, VoisinsPrecautionFixes> installationsParTenant = new HashMap<>();
    private final Map<LocataireId, UUID> patientParTenant = new HashMap<>();
    private final ReprendrePrecautionGestionnaire gestionnaire = new ReprendrePrecautionGestionnaire(memoire, memoire,
            new ReprendrePrecautionGestionnaire.Voisins(voisins, new InstallationsDuTenant(),
                    new PatientsDuTenant()),
            new ReprendrePrecautionGestionnaire.Outils(horloge(), UUID::randomUUID));

    /** Installations propres à chaque tenant, comme l'adaptateur réel sous la RLS. */
    private final class InstallationsDuTenant implements RepertoireInstallations {

        private VoisinsPrecautionFixes du(LocataireId locataire) {
            return installationsParTenant.getOrDefault(locataire, new VoisinsPrecautionFixes());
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
            return du(locataire).unite(locataire, installationId, codeUnite);
        }
    }

    /** Patients propres à chaque tenant, comme le répertoire réel sous la RLS. */
    private final class PatientsDuTenant implements RepertoirePatients {

        @Override
        public boolean existe(LocataireId locataire, String patientId) {
            return patientId.equals(String.valueOf(patientParTenant.get(locataire)));
        }

        @Override
        public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
            return List.of();
        }

        @Override
        public String inscrire(LocataireId locataire, PatientSourceVue patient) {
            throw new UnsupportedOperationException("hors du contrat de reprise");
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
    public RepriseDePrecautions reprise() {
        return (locataire, precaution) -> gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, precaution));
    }

    @Override
    public Tenant preparer() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID types = voisins.catalogue("type-precaution");
        UUID motifs = voisins.catalogue("motif-precaution");
        UUID levees = voisins.catalogue("motif-levee");
        voisins.correspondance(types, SYSTEME, TYPE, UUID.randomUUID());
        voisins.correspondance(motifs, SYSTEME, MOTIF, UUID.randomUUID());
        voisins.correspondance(levees, SYSTEME, LEVEE, UUID.randomUUID());
        VoisinsPrecautionFixes installations = new VoisinsPrecautionFixes();
        installations.installation(UUID.randomUUID(), ACTIVE, true);
        installations.installation(UUID.randomUUID(), FERMEE, false);
        installationsParTenant.put(locataire, installations);
        memoire.enregistrer(new ParametresPrecaution(locataire, new ParametresPrecaution.Designation(Optional.of(new CatalogueRef(types)),
                Optional.of(new CatalogueRef(motifs)), Optional.of(new CatalogueRef(levees)))));
        UUID patient = UUID.randomUUID();
        patientParTenant.put(locataire, patient);
        return new Tenant(locataire, patient);
    }

    @Override
    public long nombre(Tenant tenant) {
        return memoire.precautions(tenant.locataire(), List.of(new PatientRef(tenant.patient())), Optional.empty(),
                new Pagination(1, 10)).total();
    }
}

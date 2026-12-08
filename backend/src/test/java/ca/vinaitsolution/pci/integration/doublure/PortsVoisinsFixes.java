package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import ca.vinaitsolution.pci.laboratoire.application.port.ReceptionResultats;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatRecuVue;
import ca.vinaitsolution.pci.mortalite.application.port.EnregistrementDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementParcours;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.AnnulationVue;
import ca.vinaitsolution.pci.parcours.application.vue.CompletionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/** Doublures des ports publiés des modules voisins (organisation, patient, parcours, laboratoire, mortalite, exposition), observables par les tests. */
public final class PortsVoisinsFixes implements RepertoireInstallations, RepertoirePatients, EnregistrementParcours,
        TypeIdentifiantLecture, RepertoireSejours, ReceptionResultats, FusionsPatients, EnregistrementDeces,
        EnregistrementActes, EnregistrementRendezVous {

    public static final String PATIENT_INSCRIT = UUID.randomUUID().toString();

    private final Map<String, InstallationVue> installations = new HashMap<>();
    private final Map<String, UniteVue> unites = new HashMap<>();
    private final Map<String, List<String>> patients = new HashMap<>();
    private final List<PatientSourceVue> inscrits = new ArrayList<>();
    private final List<FusionRecue> fusions = new ArrayList<>();
    private final List<AdmissionVue> admissions = new ArrayList<>();
    private final List<PassageVue> passages = new ArrayList<>();
    private final List<AnnulationVue> annulations = new ArrayList<>();
    private final List<CompletionVue> completions = new ArrayList<>();
    private final Map<String, TypeIdentifiantVue> types = new HashMap<>();
    private Optional<Supplier<RuntimeException>> refusParcours = Optional.empty();
    private Optional<Supplier<RuntimeException>> refusInscription = Optional.empty();
    private final Map<String, SejourRefVue> sejours = new HashMap<>();
    private final List<ResultatRecuVue> resultats = new ArrayList<>();
    private final List<DecesSignaleVue> decesSignales = new ArrayList<>();
    private boolean estDecesModifie = true;
    private final List<ActesRecusVue> actesRecus = new ArrayList<>();
    private final Set<String> correspondancesActes = new HashSet<>();
    private final Set<String> actesEnregistres = new HashSet<>();
    private final List<RendezVousRecuVue> rendezVousRecus = new ArrayList<>();
    private final Map<String, RendezVousRecuVue> rendezVousConnus = new HashMap<>();

    /** ST-34 : réponse du module mortalite aux signalements suivants (vrai : décès créé ou modifié). */
    public void repondreAuxDeces(boolean estModifie) {
        estDecesModifie = estModifie;
    }

    public List<DecesSignaleVue> decesSignales() {
        return List.copyOf(decesSignales);
    }

    @Override
    public boolean signaler(LocataireId locataire, DecesSignaleVue signale) {
        decesSignales.add(signale);
        return estDecesModifie;
    }
    private Optional<Supplier<RuntimeException>> refusLaboratoire = Optional.empty();

    public void sejour(UUID installation, String numero, SejourRefVue sejour) {
        sejours.put(installation + "/" + numero, sejour);
    }

    public void refuserLesResultats(Supplier<RuntimeException> refus) {
        refusLaboratoire = Optional.of(refus);
    }

    @Override
    public Optional<SejourRefVue> parNumero(LocataireId locataire, String installationId, String numeroVisite) {
        return Optional.ofNullable(sejours.get(installationId + "/" + numeroVisite));
    }

    @Override
    public Optional<SejourRefVue> parId(LocataireId locataire, String sejourId) {
        return sejours.values().stream().filter(sejour -> sejour.id().toString().equals(sejourId)).findFirst();
    }

    @Override
    public Optional<SejourRefVue> enCoursLe(LocataireId locataire, String patientId, LocalDateTime moment) {
        return Optional.empty();
    }

    @Override
    public void recevoir(LocataireId locataire, ResultatRecuVue resultat) {
        refusLaboratoire.ifPresent(refus -> {
            throw refus.get();
        });
        resultats.add(resultat);
    }

    public List<ResultatRecuVue> resultats() {
        return List.copyOf(resultats);
    }

    public void type(String code, boolean actif) {
        types.put(code, new TypeIdentifiantVue(UUID.randomUUID(), code, Map.of("fr-CA", code), "LOCATAIRE", "AUCUNE",
                Optional.empty(), "MODEREE", 2, true, false, actif, Optional.empty()));
    }

    public void installation(UUID id, boolean active) {
        installations.put(id.toString(), new InstallationVue(id, "HULL", "Hôpital de Hull", LocalDate.parse("2020-01-01"),
                Optional.empty(), active, Optional.empty()));
    }

    /** Installation active de ce code (ST-30 : flux consolidé). */
    public void installation(UUID id, String code) {
        installations.put(id.toString(), new InstallationVue(id, code, "Installation " + code, LocalDate.parse("2020-01-01"),
                Optional.empty(), true, Optional.empty()));
    }

    public UUID unite(UUID installation, String code) {
        UUID id = UUID.randomUUID();
        unites.put(installation + "/" + code, new UniteVue(id, installation, code, "Unité " + code, Optional.empty()));
        return id;
    }

    public void patient(String codeType, String valeur, String... identifiants) {
        patients.put(codeType + "/" + valeur, List.of(identifiants));
    }

    /** Le module patient refuse toute inscription (ST-53, CA-6). */
    public void refuserLesInscriptions(Supplier<RuntimeException> refus) {
        refusInscription = Optional.of(refus);
    }

    public void refuserLeParcours(Supplier<RuntimeException> refus) {
        refusParcours = Optional.of(refus);
    }

    @Override
    public Optional<InstallationVue> installationDeCode(LocataireId locataire, String code) {
        return installations.values().stream().filter(installation -> installation.code().equals(code)).findFirst();
    }

    @Override
    public Optional<InstallationVue> installation(LocataireId locataire, String installationId) {
        return Optional.ofNullable(installations.get(installationId));
    }

    @Override
    public Optional<UniteVue> unite(LocataireId locataire, String installationId, String codeUnite) {
        return Optional.ofNullable(unites.get(installationId + "/" + codeUnite));
    }

    @Override
    public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
        return patients.getOrDefault(codeType + "/" + valeur, List.of());
    }

    @Override
    public boolean existe(LocataireId locataire, String patientId) {
        return patients.values().stream().anyMatch(identifiants -> identifiants.contains(patientId));
    }

    /** Fusion transmise au module patient (ST-38). */
    public record FusionRecue(String survivant, String absorbe, String origine) {
    }

    /** Comme le module patient : deux dossiers déjà réunis (même survivant) laissent la fusion sans effet. */
    @Override
    public boolean fusionner(LocataireId locataire, String survivant, String absorbe, String origine) {
        fusions.add(new FusionRecue(survivant, absorbe, origine));
        return !survivant.equals(absorbe);
    }

    public List<FusionRecue> fusions() {
        return List.copyOf(fusions);
    }

    @Override
    public String inscrire(LocataireId locataire, PatientSourceVue patient) {
        refusInscription.ifPresent(refus -> {
            throw refus.get();
        });
        inscrits.add(patient);
        return PATIENT_INSCRIT;
    }

    @Override
    public void admettre(LocataireId locataire, AdmissionVue admission) {
        refusParcours.ifPresent(refus -> {
            throw refus.get();
        });
        admissions.add(admission);
    }

    @Override
    public void passer(LocataireId locataire, PassageVue passage) {
        passages.add(passage);
    }

    @Override
    public void annuler(LocataireId locataire, AnnulationVue annulation) {
        annulations.add(annulation);
    }

    public List<AnnulationVue> annulations() {
        return List.copyOf(annulations);
    }

    /** ST-16 a : séjour connu s'il a été admis ici ou déclaré par {@code sejour(...)} ; la complétion est retenue. */
    @Override
    public boolean completer(LocataireId locataire, CompletionVue completion) {
        boolean connu = admissions.stream().anyMatch(admission -> admission.numeroVisite().equals(completion.numeroVisite()))
                || sejours.containsKey(completion.installationId() + "/" + completion.numeroVisite());
        if (connu) {
            completions.add(completion);
        }
        return connu;
    }

    public List<CompletionVue> completions() {
        return List.copyOf(completions);
    }

    @Override
    public List<TypeIdentifiantVue> lister(LocataireId locataire, boolean actifsSeulement) {
        return List.copyOf(types.values());
    }

    @Override
    public Optional<TypeIdentifiantVue> parCode(LocataireId locataire, String code) {
        return Optional.ofNullable(types.get(code));
    }

    @Override
    public Optional<TypeIdentifiantVue> parIdentifiant(LocataireId locataire, TypeIdentifiantId id) {
        return types.values().stream().filter(type -> type.id().equals(id.valeur())).findFirst();
    }

    public List<PatientSourceVue> inscrits() {
        return List.copyOf(inscrits);
    }

    public List<AdmissionVue> admissions() {
        return List.copyOf(admissions);
    }

    public List<PassageVue> passages() {
        return List.copyOf(passages);
    }

    /** ST-46 : le module exposition traduit ce code de la source en un type d'exposition, pour ce tenant seulement. */
    public void correspondanceActe(LocataireId locataire, String systemeSource, String code) {
        correspondancesActes.add(locataire + "/" + systemeSource + "/" + code);
    }

    public List<ActesRecusVue> actesRecus() {
        return List.copyOf(actesRecus);
    }

    @Override
    public int enregistrer(LocataireId locataire, ActesRecusVue actes) {
        actesRecus.add(actes);
        return (int) actes.actes().stream()
                .filter(acte -> correspondancesActes.contains(locataire + "/" + actes.systemeSource() + "/" + acte.code()))
                .filter(acte -> actesEnregistres.add(locataire + "/" + actes.patientId() + "/" + acte.code() + "/" + acte.moment()))
                .count();
    }

    public List<RendezVousRecuVue> rendezVousRecus() {
        return List.copyOf(rendezVousRecus);
    }

    /**
     * Comme le module parcours : création, nouvelle version si le rendez-vous change, annulation d'un rendez-vous connu et prévu ;
     * refus pour un autre patient. Le signalement n'est qu'observé ({@link #rendezVousRecus()}).
     */
    @Override
    public boolean recevoir(LocataireId locataire, RendezVousRecuVue recu) {
        rendezVousRecus.add(recu);
        String cle = locataire + "/" + recu.source().systeme() + "/" + recu.source().identifiant();
        Optional<RendezVousRecuVue> connu = Optional.ofNullable(rendezVousConnus.get(cle));
        if (connu.filter(precedent -> !precedent.patientId().equals(recu.patientId())).isPresent()) {
            throw new RegleMetierViolee("parcours.rendez-vous.autre-patient");
        }
        if (connu.isEmpty() && recu.estAnnule() || connu.filter(precedent -> memeEtat(precedent, recu)).isPresent()) {
            return false;
        }
        rendezVousConnus.put(cle, recu);
        return true;
    }

    private static boolean memeEtat(RendezVousRecuVue precedent, RendezVousRecuVue recu) {
        return precedent.estAnnule() == recu.estAnnule() && (recu.estAnnule() || precedent.debut().equals(recu.debut())
                && precedent.installationId().equals(recu.installationId()) && precedent.clinique().equals(recu.clinique()));
    }
}

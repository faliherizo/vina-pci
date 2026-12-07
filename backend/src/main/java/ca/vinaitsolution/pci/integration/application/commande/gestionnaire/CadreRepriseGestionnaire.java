package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.mappeur.RepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IdentiteReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * Cadre commun des reprises du système maison (ST-47 à ST-50, ADR 0050), quelle que soit la nature : provenance exigée (type
 * d'identifiant actif et système source ; système source seul pour une nature sans patient), patient rapproché par le type
 * d'identifiant (empreinte) ou, absent, créé à partir de l'identification du fichier (ST-53), issue d'une ligne confiée au module propriétaire, et rapport conservé — volumes et lignes rejetées par
 * numéro et code, jamais la valeur d'un identifiant.
 */
public class CadreRepriseGestionnaire {

    static final String TYPE_IDENTIFIANT_INCONNU = "integration.reprise.type-identifiant-inconnu";
    static final String SYSTEME_SOURCE_INVALIDE = "integration.reprise.systeme-source-invalide";
    static final String PATIENT_INTROUVABLE = "integration.reprise.patient-introuvable";
    static final String PATIENT_AMBIGU = "integration.reprise.patient-ambigu";
    private static final int LONGUEUR_SYSTEME = 30;

    private final TypeIdentifiantLecture types;
    private final RepertoirePatients patients;
    private final RepriseRepository reprises;
    private final ChargerLotMigrationGestionnaire.Outils outils;

    public CadreRepriseGestionnaire(TypeIdentifiantLecture types, RepertoirePatients patients, RepriseRepository reprises,
                        ChargerLotMigrationGestionnaire.Outils outils) {
        this.types = types;
        this.patients = patients;
        this.reprises = reprises;
        this.outils = outils;
    }

    /**
     * Ligne lue à rapprocher : son numéro dans le fichier, la valeur de l'identifiant du patient et, si le fichier la porte,
     * l'identification qui permet de créer son dossier (ST-53).
     */
    public record LigneDuPatient(int numero, String identifiant, Optional<IdentiteReprise> identite) {

        public LigneDuPatient {
            Objects.requireNonNull(identite, "identite");
        }

        @Override
        public String toString() {
            return "LigneDuPatient[numero=" + numero + ", identifiant=***]";
        }
    }

    /** Type d'identifiant actif du tenant et système source d'au plus 30 caractères, sinon refus de la reprise entière (400). */
    public void exigerProvenance(LocataireId locataire, SaisieRepriseVue saisie) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        boolean estTypeActif = Optional.ofNullable(saisie.typeIdentifiant()).filter(code -> !code.isBlank())
                .flatMap(code -> types.parCode(locataire, code)).filter(TypeIdentifiantVue::estActif).isPresent();
        if (!estTypeActif) {
            erreurs.add(new ErreurChamp("typeIdentifiant", TYPE_IDENTIFIANT_INCONNU));
        }
        erreurSysteme(saisie).ifPresent(erreurs::add);
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /**
     * Provenance d'une nature sans patient (éclosions, ST-50) : seul le système source, d'au plus 30 caractères, est exigé ; le type
     * d'identifiant n'a pas d'objet et n'est pas contrôlé.
     */
    public void exigerSystemeSource(SaisieRepriseVue saisie) {
        erreurSysteme(saisie).ifPresent(erreur -> {
            throw new ValidationEchouee(List.of(erreur));
        });
    }

    private static Optional<ErreurChamp> erreurSysteme(SaisieRepriseVue saisie) {
        String systeme = saisie.systemeSource();
        boolean estValide = systeme != null && !systeme.isBlank() && systeme.strip().length() <= LONGUEUR_SYSTEME;
        return estValide ? Optional.empty() : Optional.of(new ErreurChamp("systemeSource", SYSTEME_SOURCE_INVALIDE));
    }

    /** Portée choisie par le pilote (ST-52), validée au jour de l'horloge ; sans date saisie, 2 ans avant ce jour. */
    public PorteeReprise portee(SaisieRepriseVue saisie) {
        return PorteeReprise.de(saisie.portee().depuis(), saisie.portee().agents(), outils.horloge().aujourdhui());
    }

    /** Nature reprise et portée appliquée, consignées au rapport. */
    public record Nature(NatureReprise nature, PorteeReprise portee) {
    }

    /**
     * Rapproche le patient de la ligne puis la confie au module propriétaire ({@code estDoublon} rend vrai pour un doublon) ; un patient
     * introuvable ou ambigu, ou un refus métier du module, rejette la ligne avec son code stable.
     */
    public IssueLigneReprise reprendre(LocataireId locataire, String typeIdentifiant, LigneDuPatient ligne, Predicate<UUID> estDoublon) {
        List<String> trouves = patients.rapprocher(locataire, typeIdentifiant, ligne.identifiant());
        if (trouves.size() > 1) {
            return IssueLigneReprise.rejetee(ligne.numero(), PATIENT_AMBIGU);
        }
        if (trouves.isEmpty() && ligne.identite().isEmpty()) {
            return IssueLigneReprise.rejetee(ligne.numero(), PATIENT_INTROUVABLE);
        }
        return confier(ligne.numero(), () -> estDoublon.test(UUID.fromString(trouves.isEmpty()
                ? inscrire(locataire, typeIdentifiant, ligne) : trouves.getFirst())));
    }

    /**
     * Crée le dossier de l'usager absent (ST-53) : identifiant de la ligne sous le type choisi, sans installation, nom, prénom et date
     * de naissance ; le module {@code patient} chiffre le nom (ADR 0040). Un refus métier rejette la ligne avec son code.
     */
    private String inscrire(LocataireId locataire, String typeIdentifiant, LigneDuPatient ligne) {
        IdentiteReprise identite = ligne.identite().orElseThrow();
        return patients.inscrire(locataire, new PatientSourceVue(identite.nom(), identite.prenom(), identite.naissance(),
                List.of(new PatientSourceVue.Identifiant(typeIdentifiant, Optional.empty(), ligne.identifiant())), Optional.empty()));
    }

    /**
     * Confie une ligne lue au module propriétaire ({@code estDoublon} rend vrai pour un doublon), sans rapprochement de patient
     * (éclosions, ST-50) ; un refus métier du module rejette la ligne avec son code stable.
     */
    public IssueLigneReprise confier(int numero, BooleanSupplier estDoublon) {
        try {
            return IssueLigneReprise.de(numero, estDoublon.getAsBoolean() ? IssueLigneReprise.Sort.DOUBLON : IssueLigneReprise.Sort.REPRISE);
        } catch (ExceptionMetier refus) {
            return IssueLigneReprise.rejetee(numero, RecevoirMessageGestionnaire.motif(refus));
        }
    }

    /** Enregistre le rapport de la reprise, signé du pilote, et le rend. */
    public RepriseVue conclure(LocataireId locataire, Nature nature, Acteur auteur, List<IssueLigneReprise> issues) {
        Reprise reprise = new Reprise(new RepriseId(outils.generateur().nouveau()), locataire, nature.nature(),
                new Reprise.Chargement(outils.horloge().maintenant(), auteur), nature.portee(), BilanReprise.de(issues));
        reprises.ajouter(reprise);
        return RepriseMappeur.vue(reprise);
    }
}

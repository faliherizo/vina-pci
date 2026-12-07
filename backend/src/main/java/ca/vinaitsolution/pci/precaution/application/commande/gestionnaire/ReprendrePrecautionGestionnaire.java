package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.precaution.application.commande.ReprendrePrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Reprend une précaution additionnelle d'un système source (ST-48, ADR 0050) : patient du tenant exigé d'abord
 * ({@code precaution.patient-introuvable}, API1), installation trouvée par son code (active si la
 * précaution est en cours), codes du type, du motif et du motif de levée traduits par les correspondances du référentiel dans les
 * catalogues désignés (MT-04), dates non futures ; une précaution du même patient, du même type et du même début est un doublon
 * (reprise relançable, B.7.18), décidé après la validation : il se reconnaît au type traduit. La période reste contrôlée par l'agrégat ({@code precaution.periode-invalide}).
 */
public class ReprendrePrecautionGestionnaire {

    static final String INSTALLATION_INCONNUE = "precaution.reprise.installation-inconnue";
    static final String INSTALLATION_INACTIVE = "precaution.reprise.installation-inactive";
    static final String TYPE_SANS_CORRESPONDANCE = "precaution.reprise.type-sans-correspondance";
    static final String MOTIF_SANS_CORRESPONDANCE = "precaution.reprise.motif-sans-correspondance";
    static final String MOTIF_LEVEE_SANS_CORRESPONDANCE = "precaution.reprise.motif-levee-sans-correspondance";
    static final String DEBUT_FUTUR = "precaution.reprise.debut-futur";
    static final String FIN_FUTURE = "precaution.reprise.fin-future";

    private final PrecautionRepository precautions;
    private final ParametresPrecautionRepository parametres;
    private final Voisins voisins;
    private final Outils outils;

    /** Ports publiés des modules voisins : catalogues (correspondances), installations et patients du tenant. */
    public record Voisins(ValeursCatalogue catalogues, RepertoireInstallations installations, RepertoirePatients patients) {
    }

    /** Horloge (dates futures) et générateur d'identifiants. */
    public record Outils(Horloge horloge, GenerateurIdentifiant generateur) {
    }

    public ReprendrePrecautionGestionnaire(PrecautionRepository precautions, ParametresPrecautionRepository parametres, Voisins voisins,
                                           Outils outils) {
        this.precautions = precautions;
        this.parametres = parametres;
        this.voisins = voisins;
        this.outils = outils;
    }

    public IssueReprisePrecautionVue traiter(ReprendrePrecautionCommande commande) {
        LocataireId locataire = commande.locataire();
        PrecautionReprisVue reprise = commande.precaution();
        if (!voisins.patients().existe(locataire, reprise.patient().toString())) {
            throw new PatientInconnu();
        }
        Traduction traduction = traduire(locataire, reprise);
        exigerValide(reprise, traduction);
        PatientRef patient = new PatientRef(reprise.patient());
        ValeurRef type = new ValeurRef(traduction.type().orElseThrow());
        if (precautions.existe(locataire, patient, type, reprise.debut())) {
            return IssueReprisePrecautionVue.DOUBLON;
        }
        Declaration declaration = new Declaration(patient, new InstallationRef(traduction.installation().orElseThrow().id()),
                new Declaration.Motivation(type, new ValeurRef(traduction.motif().orElseThrow())), reprise.debut());
        Optional<Levee> levee = reprise.levee().map(fin -> new Levee(fin.fin(), new ValeurRef(traduction.motifLevee().orElseThrow())));
        PrecautionId id = new PrecautionId(outils.generateur().nouveau());
        precautions.ajouter(new Precaution(id, locataire, declaration, levee));
        annoter(locataire, id, reprise.origine());
        return IssueReprisePrecautionVue.REPRISE;
    }

    /** Conserve les notes et le prélèvement d'origine d'une précaution reprise (ST-54), s'il y en a. */
    private void annoter(LocataireId locataire, PrecautionId id, PrecautionReprisVue.Origine lue) {
        OriginePrecaution origine = new OriginePrecaution(lue.notes(), lue.prelevementLe(), lue.resultat());
        if (!origine.estVide()) {
            precautions.annoter(locataire, id, origine);
        }
    }

    private Traduction traduire(LocataireId locataire, PrecautionReprisVue reprise) {
        Correspondances correspondances = new Correspondances(locataire, parametres.charger(locataire).designation(),
                reprise.source().systeme());
        Optional<UUID> motifLevee = reprise.levee().flatMap(levee -> valeur(correspondances, RolePrecaution.MOTIF_LEVEE, levee.motif()));
        return new Traduction(voisins.installations().installationDeCode(locataire, reprise.source().installation()),
                valeur(correspondances, RolePrecaution.TYPE, reprise.source().type()),
                valeur(correspondances, RolePrecaution.MOTIF, reprise.source().motif()), motifLevee);
    }

    /** Valeur du catalogue désigné pour ce rôle qui correspond au code du système source ; vide sans catalogue ni correspondance. */
    private Optional<UUID> valeur(Correspondances correspondances, RolePrecaution role, String code) {
        return correspondances.designation().catalogue(role)
                .flatMap(catalogue -> voisins.catalogues().resoudre(correspondances.locataire(), catalogue.valeur().toString(),
                        correspondances.systeme(), code))
                .map(ValeurCatalogueVue::id);
    }

    /** Où chercher les correspondances : tenant, catalogues qu'il a désignés, système source des codes. */
    private record Correspondances(LocataireId locataire, ParametresPrecaution.Designation designation, String systeme) {
    }

    private void exigerValide(PrecautionReprisVue reprise, Traduction traduction) {
        List<ErreurChamp> erreurs = Stream.of(erreurInstallation(reprise, traduction.installation()),
                        absente("typeId", traduction.type(), TYPE_SANS_CORRESPONDANCE),
                        absente("motifId", traduction.motif(), MOTIF_SANS_CORRESPONDANCE),
                        reprise.levee().flatMap(levee -> absente("motifLevee", traduction.motifLevee(), MOTIF_LEVEE_SANS_CORRESPONDANCE)),
                        future("debut", reprise.debut(), DEBUT_FUTUR),
                        reprise.levee().flatMap(levee -> future("fin", levee.fin(), FIN_FUTURE)))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Installation inconnue du tenant ; inactive aujourd'hui pour une précaution encore en cours. */
    private static Optional<ErreurChamp> erreurInstallation(PrecautionReprisVue reprise, Optional<InstallationVue> installation) {
        if (installation.isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_INCONNUE));
        }
        boolean estEnCoursHorsInstallationActive = reprise.levee().isEmpty() && !installation.get().estActive();
        return estEnCoursHorsInstallationActive ? Optional.of(new ErreurChamp("installationId", INSTALLATION_INACTIVE)) : Optional.empty();
    }

    private static Optional<ErreurChamp> absente(String champ, Optional<UUID> valeur, String code) {
        return valeur.isPresent() ? Optional.empty() : Optional.of(new ErreurChamp(champ, code));
    }

    private Optional<ErreurChamp> future(String champ, LocalDateTime moment, String code) {
        return moment.toLocalDate().isAfter(outils.horloge().aujourdhui()) ? Optional.of(new ErreurChamp(champ, code)) : Optional.empty();
    }

    /** Installation et valeurs résolues ; vide : inconnue ou sans correspondance. */
    private record Traduction(Optional<InstallationVue> installation, Optional<UUID> type, Optional<UUID> motif,
                              Optional<UUID> motifLevee) {
    }
}

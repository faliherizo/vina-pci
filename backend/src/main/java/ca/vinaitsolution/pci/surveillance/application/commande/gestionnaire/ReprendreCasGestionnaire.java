package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.commande.ReprendreCasCommande;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Reprend un cas de surveillance historique d'un système source (ST-49, ADR 0050, ADR 0053) : patient du tenant exigé d'abord
 * ({@code surveillance.patient.introuvable}, API1), installation trouvée par son code et ouverte à la date du début, codes du
 * programme et de l'état traduits par les correspondances du référentiel dans les catalogues désignés (MT-04), début non futur ; un
 * cas du même patient, du même programme et du même début est un doublon (reprise relançable, B.7.18), décidé après la validation :
 * il se reconnaît au programme traduit. Séjour et acquisition sont établis comme pour un cas déclaré (ST-16 b, ST-17). Le cas repris
 * porte l'état historique, sans décision : aucun événement n'est publié, donc aucune transmission (ST-21).
 */
public class ReprendreCasGestionnaire {

    static final String INSTALLATION_INCONNUE = "surveillance.reprise.installation-inconnue";
    static final String INSTALLATION_FERMEE = "surveillance.reprise.installation-fermee";
    static final String PROGRAMME_SANS_CORRESPONDANCE = "surveillance.reprise.programme-sans-correspondance";
    static final String ETAT_SANS_CORRESPONDANCE = "surveillance.reprise.etat-sans-correspondance";
    static final String DEBUT_FUTUR = "surveillance.reprise.debut-futur";
    static final String SYSTEME_SOURCE_INVALIDE = "surveillance.reprise.systeme-source-invalide";
    /** Longueur de la colonne {@code cas.repris_de} : le module borne lui-même ce qu'il écrit, sans se fier à l'appelant du port. */
    static final int SYSTEME_SOURCE_MAX = 30;

    private final ContexteCasGestionnaire contexte;
    private final ParametresSurveillanceRepository parametres;
    private final Voisins voisins;
    private final Outils outils;

    /** Ports publiés des modules voisins : catalogues (correspondances) et installations du tenant. */
    public record Voisins(ValeursCatalogue catalogues, RepertoireInstallations installations) {
    }

    /** Identifiants, horloge (date future, moment du signalement) et calcul de l'acquisition (ST-17). */
    public record Outils(GenerateurIdentifiant generateur, Horloge horloge, AcquisitionCasGestionnaire acquisition) {
    }

    public ReprendreCasGestionnaire(ContexteCasGestionnaire contexte, ParametresSurveillanceRepository parametres, Voisins voisins,
                                    Outils outils) {
        this.contexte = contexte;
        this.parametres = parametres;
        this.voisins = voisins;
        this.outils = outils;
    }

    public IssueRepriseCasVue traiter(ReprendreCasCommande commande) {
        LocataireId locataire = commande.locataire();
        CasReprisVue reprise = commande.cas();
        contexte.exigerPatient(locataire, reprise.patient());
        Traduction traduction = traduire(locataire, reprise);
        exigerValide(reprise, traduction);
        PatientRef patient = new PatientRef(reprise.patient());
        ValeurRef programme = new ValeurRef(traduction.programme().orElseThrow());
        if (contexte.depot().existe(locataire, patient, programme, reprise.debut())) {
            return IssueRepriseCasVue.DOUBLON;
        }
        contexte.depot().ajouter(Cas.reprendre(new Cas.Identite(new CasId(outils.generateur().nouveau()), locataire, patient),
                constat(locataire, reprise, programme, traduction), new Cas.Historique(new ValeurRef(traduction.etat().orElseThrow()),
                new OrigineCas.Reprise(new Acteur(reprise.pilote()), reprise.source().systeme())), outils.horloge().maintenant()));
        return IssueRepriseCasVue.REPRISE;
    }

    /** Constat du cas repris : installation traduite, séjour en cours au début et acquisition calculée comme pour une déclaration. */
    private ConstatCas constat(LocataireId locataire, CasReprisVue reprise, ValeurRef programme, Traduction traduction) {
        Optional<SejourRefVue> sejour = outils.acquisition().sejourEnCours(locataire, reprise.patient(), reprise.debut());
        return new ConstatCas(programme, Optional.of(new InstallationRef(traduction.installation().orElseThrow().id())), reprise.debut(),
                outils.acquisition().pourResultat(locataire, sejour, reprise.debut().atStartOfDay()),
                sejour.map(SejourRefVue::id).map(SejourRef::new));
    }

    private Traduction traduire(LocataireId locataire, CasReprisVue reprise) {
        ParametresSurveillance courants = parametres.charger(locataire);
        String systeme = reprise.source().systeme();
        return new Traduction(voisins.installations().installationDeCode(locataire, reprise.source().installation()),
                valeur(locataire, courants.programmes(), systeme, reprise.source().programme()),
                valeur(locataire, courants.workflow().etats(), systeme, reprise.source().etat()));
    }

    /** Valeur du catalogue désigné qui correspond au code du système source ; vide sans catalogue désigné ni correspondance. */
    private Optional<UUID> valeur(LocataireId locataire, Optional<CatalogueRef> catalogue, String systeme, String code) {
        return catalogue.flatMap(designe -> voisins.catalogues().resoudre(locataire, designe.valeur().toString(), systeme, code))
                .map(ValeurCatalogueVue::id);
    }

    private void exigerValide(CasReprisVue reprise, Traduction traduction) {
        List<ErreurChamp> erreurs = Stream.of(erreurSysteme(reprise.source().systeme()),
                        erreurInstallation(reprise.debut(), traduction.installation()),
                        absente("programmeId", traduction.programme(), PROGRAMME_SANS_CORRESPONDANCE),
                        absente("etatId", traduction.etat(), ETAT_SANS_CORRESPONDANCE),
                        erreurDebut(reprise.debut()))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Système source vide ou plus long que la colonne qui le conserve. */
    private static Optional<ErreurChamp> erreurSysteme(String systeme) {
        boolean estValide = !systeme.isBlank() && systeme.length() <= SYSTEME_SOURCE_MAX;
        return estValide ? Optional.empty() : Optional.of(new ErreurChamp("systemeSource", SYSTEME_SOURCE_INVALIDE));
    }

    /** Installation inconnue du tenant, ou qui n'était pas ouverte le jour du début (fin de période exclue, comme l'organisation). */
    private static Optional<ErreurChamp> erreurInstallation(LocalDate debut, Optional<InstallationVue> installation) {
        if (installation.isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_INCONNUE));
        }
        boolean estOuverte = !debut.isBefore(installation.get().activeDu())
                && installation.get().activeAu().map(debut::isBefore).orElse(true);
        return estOuverte ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_FERMEE));
    }

    private static Optional<ErreurChamp> absente(String champ, Optional<UUID> valeur, String code) {
        return valeur.isPresent() ? Optional.empty() : Optional.of(new ErreurChamp(champ, code));
    }

    private Optional<ErreurChamp> erreurDebut(LocalDate debut) {
        return debut.isAfter(outils.horloge().aujourdhui()) ? Optional.of(new ErreurChamp("debut", DEBUT_FUTUR)) : Optional.empty();
    }

    /** Installation et valeurs résolues ; vide : inconnue ou sans correspondance. */
    private record Traduction(Optional<InstallationVue> installation, Optional<UUID> programme, Optional<UUID> etat) {
    }
}

package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.ReprendreEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reprend une éclosion historique d'un système source (ST-50, ADR 0050) : système source borné par le module lui-même, numéro
 * conforme (règle 4), installations trouvées par leur code dans le tenant et ouvertes pendant l'éclosion, codes de la catégorie, de
 * l'agent et des mesures traduits par les correspondances du référentiel dans les catalogues désignés (MT-04), dates non futures.
 * Une éclosion du même numéro et du même début est un doublon (reprise relançable, B.7.18) ; un numéro pris par une autre éclosion
 * est refusé. L'éclosion reprise porte son état historique (clôturée ou ouverte), signé du pilote : aucun événement n'est publié et
 * aucun cas n'est rattaché.
 */
public class ReprendreEclosionGestionnaire {

    static final String SYSTEME_SOURCE_INVALIDE = "eclosion.reprise.systeme-source-invalide";
    static final String INSTALLATION_INCONNUE = "eclosion.reprise.installation-inconnue";
    static final String INSTALLATION_FERMEE = "eclosion.reprise.installation-fermee";
    static final String CATEGORIE_SANS_CORRESPONDANCE = "eclosion.reprise.categorie-sans-correspondance";
    static final String AGENT_SANS_CORRESPONDANCE = "eclosion.reprise.agent-sans-correspondance";
    static final String MESURE_SANS_CORRESPONDANCE = "eclosion.reprise.mesure-sans-correspondance";
    static final String DEBUT_FUTUR = "eclosion.reprise.debut-futur";
    static final String FIN_FUTURE = "eclosion.reprise.fin-future";

    private final EclosionRepository eclosions;
    private final ParametresEclosionRepository parametres;
    private final Voisins voisins;
    private final Outils outils;

    /** Ports publiés des modules voisins : catalogues (correspondances) et installations du tenant. */
    public record Voisins(ValeursCatalogue catalogues, RepertoireInstallations installations) {
    }

    /** Identifiants et horloge (dates futures, signature de la reprise). */
    public record Outils(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public ReprendreEclosionGestionnaire(EclosionRepository eclosions, ParametresEclosionRepository parametres, Voisins voisins,
                                         Outils outils) {
        this.eclosions = eclosions;
        this.parametres = parametres;
        this.voisins = voisins;
        this.outils = outils;
    }

    public IssueRepriseEclosionVue traiter(ReprendreEclosionCommande commande) {
        LocataireId locataire = commande.locataire();
        EclosionReprisVue reprise = commande.eclosion();
        if (estDoublon(locataire, reprise)) {
            return IssueRepriseEclosionVue.DOUBLON;
        }
        Traduction traduction = traduire(locataire, reprise);
        exigerValide(reprise, traduction);
        NumeroEclosion numero = new NumeroEclosion(reprise.numero());
        if (eclosions.numeroUtilise(locataire, numero)) {
            throw new NumeroDejaUtilise();
        }
        eclosions.ajouter(eclosion(locataire, reprise, traduction));
        return IssueRepriseEclosionVue.REPRISE;
    }

    /**
     * Doublon cherché avant toute traduction : sa clé (numéro et début) est lue telle quelle dans le fichier, si bien qu'une relance
     * reste sans risque même après le retrait d'une correspondance ou la fermeture d'une installation.
     */
    private boolean estDoublon(LocataireId locataire, EclosionReprisVue reprise) {
        return NumeroEclosion.estValide(reprise.numero())
                && eclosions.existe(locataire, new NumeroEclosion(reprise.numero()), reprise.periode().debut());
    }

    /** Éclosion historique : ouverture et clôture éventuelle signées du pilote au moment de la reprise, origine reprise. */
    private Eclosion eclosion(LocataireId locataire, EclosionReprisVue reprise, Traduction traduction) {
        Signature signature = new Signature(new Acteur(reprise.pilote()), outils.horloge().maintenant());
        Eclosion.Ouverture ouverture = new Eclosion.Ouverture(new NumeroEclosion(reprise.numero()),
                new ValeurRef(traduction.categorie().orElseThrow()), traduction.agent().map(ValeurRef::new), reprise.periode().debut(),
                signature, Optional.of(new SystemeSource(reprise.source().systeme())));
        Eclosion.Perimetre perimetre = new Eclosion.Perimetre(traduction.installations().stream().flatMap(Optional::stream)
                .map(installation -> new InstallationRef(installation.id())).collect(Collectors.toUnmodifiableSet()),
                traduction.mesures().stream().flatMap(Optional::stream).map(ValeurRef::new).collect(Collectors.toUnmodifiableSet()));
        return Eclosion.reprendre(new Eclosion.Identite(new EclosionId(outils.generateur().nouveau()), locataire), ouverture, perimetre,
                reprise.periode().cloture().map(fin -> new Cloture(fin, signature)));
    }

    private Traduction traduire(LocataireId locataire, EclosionReprisVue reprise) {
        ParametresEclosion.Designation designation = parametres.charger(locataire).designation();
        EclosionReprisVue.Source source = reprise.source();
        return new Traduction(source.installations().stream()
                .map(code -> voisins.installations().installationDeCode(locataire, code)).toList(),
                valeur(locataire, designation.categories(), source.systeme(), source.categorie()),
                source.agent().flatMap(code -> valeur(locataire, designation.agents(), source.systeme(), code)),
                source.mesures().stream().map(code -> valeur(locataire, designation.mesures(), source.systeme(), code)).toList());
    }

    /** Valeur du catalogue désigné qui correspond au code du système source ; vide sans catalogue désigné ni correspondance. */
    private Optional<UUID> valeur(LocataireId locataire, Optional<CatalogueRef> catalogue, String systeme, String code) {
        return catalogue.flatMap(designe -> voisins.catalogues().resoudre(locataire, designe.valeur().toString(), systeme, code))
                .map(ValeurCatalogueVue::id);
    }

    private void exigerValide(EclosionReprisVue reprise, Traduction traduction) {
        EclosionReprisVue.Periode periode = reprise.periode();
        List<ErreurChamp> erreurs = Stream.of(
                        erreur("systemeSource", !SystemeSource.estValide(reprise.source().systeme()), SYSTEME_SOURCE_INVALIDE),
                        erreur("numero", !NumeroEclosion.estValide(reprise.numero()), OuvrirEclosionGestionnaire.NUMERO_INVALIDE),
                        erreurInstallations(periode, traduction.installations()),
                        erreur("categorieId", traduction.categorie().isEmpty(), CATEGORIE_SANS_CORRESPONDANCE),
                        erreur("agentId", reprise.source().agent().isPresent() && traduction.agent().isEmpty(), AGENT_SANS_CORRESPONDANCE),
                        erreur("mesures", traduction.mesures().stream().anyMatch(Optional::isEmpty), MESURE_SANS_CORRESPONDANCE),
                        erreur("debut", periode.debut().isAfter(aujourdhui()), DEBUT_FUTUR),
                        erreur("fin", periode.cloture().filter(fin -> fin.isAfter(aujourdhui())).isPresent(), FIN_FUTURE))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }

    /** Aucune installation, une installation inconnue du tenant, ou une installation fermée pendant toute la période. */
    private Optional<ErreurChamp> erreurInstallations(EclosionReprisVue.Periode periode, List<Optional<InstallationVue>> installations) {
        if (installations.isEmpty()) {
            return Optional.of(new ErreurChamp("lieux", ContexteEclosionGestionnaire.LIEUX_REQUIS));
        }
        if (installations.stream().anyMatch(Optional::isEmpty)) {
            return Optional.of(new ErreurChamp("lieux", INSTALLATION_INCONNUE));
        }
        LocalDate fin = periode.cloture().orElse(aujourdhui());
        return erreur("lieux", installations.stream().flatMap(Optional::stream)
                .anyMatch(installation -> !estOuverte(installation, periode.debut(), fin)), INSTALLATION_FERMEE);
    }

    /** Ouverte au moins un jour de la période (fin de l'activité exclue, comme l'organisation) ; fermée depuis : admise. */
    private static boolean estOuverte(InstallationVue installation, LocalDate debut, LocalDate fin) {
        return !installation.activeDu().isAfter(fin) && installation.activeAu().map(debut::isBefore).orElse(true);
    }

    private static Optional<ErreurChamp> erreur(String champ, boolean estFautif, String code) {
        return estFautif ? Optional.of(new ErreurChamp(champ, code)) : Optional.empty();
    }

    private LocalDate aujourdhui() {
        return outils.horloge().aujourdhui();
    }

    /** Installations et valeurs résolues ; vide : inconnue ou sans correspondance. */
    private record Traduction(List<Optional<InstallationVue>> installations, Optional<UUID> categorie, Optional<UUID> agent,
                              List<Optional<UUID>> mesures) {
    }
}

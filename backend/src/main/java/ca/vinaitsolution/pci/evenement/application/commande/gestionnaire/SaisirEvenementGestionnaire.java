package ca.vinaitsolution.pci.evenement.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.evenement.application.commande.SaisirEvenementCommande;
import ca.vinaitsolution.pci.evenement.application.port.UniteDeTravailEvenement;
import ca.vinaitsolution.pci.evenement.application.vue.SaisieEvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PermissionEvenement;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Saisit un événement dans la fiche (MT-06 b, règle 4, CA-1, CA-2) : patient du tenant (404), formulaire publié, installation de
 * la portée de saisie, moment non futur, valeurs contrôlées selon la version publiée ; toutes les erreurs de champ ensemble.
 */
public class SaisirEvenementGestionnaire {

    static final String FORMULAIRE_INCONNU = "evenement.formulaire-inconnu";
    static final String INSTALLATION_HORS_PORTEE = "evenement.installation-hors-portee";
    static final String MOMENT_REQUIS = "evenement.moment-requis";
    static final String MOMENT_FUTUR = "evenement.moment-futur";

    private final EvenementRepository evenements;
    private final Voisins voisins;
    private final ControleValeursGestionnaire controle;
    private final Services services;

    /** Ports publiés des modules voisins et portée de l'utilisateur. */
    public record Voisins(RepertoirePatients patients, RepertoireInstallations installations, RepertoireFormulaires formulaires,
                          PorteeUtilisateur portee) {
    }

    /** Services injectés : identifiants, horloge, signalement des complications (ST-23) et atomicité de la saisie. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge, SignalementComplicationGestionnaire signalement,
                           UniteDeTravailEvenement uniteDeTravail) {
    }

    public SaisirEvenementGestionnaire(EvenementRepository evenements, Voisins voisins, ControleValeursGestionnaire controle, Services services) {
        this.evenements = evenements;
        this.voisins = voisins;
        this.controle = controle;
        this.services = services;
    }

    public EvenementId traiter(SaisirEvenementCommande commande) {
        LocataireId locataire = commande.locataire();
        if (!voisins.patients().existe(locataire, commande.patient().toString())) {
            throw new PatientInconnu();
        }
        SaisieEvenementVue saisie = commande.saisie();
        Optional<FormulairePublieVue> formulaire = saisie.formulaire().flatMap(id -> voisins.formulaires().publie(locataire, id.toString()));
        List<ErreurChamp> erreurs = new ArrayList<>();
        formulaire.ifPresentOrElse(publie -> erreurs.addAll(controle.erreurs(locataire, publie, saisie.valeurs())),
                () -> erreurs.add(new ErreurChamp("formulaireId", FORMULAIRE_INCONNU)));
        erreurInstallation(locataire, saisie).ifPresent(erreurs::add);
        erreurMoment(saisie).ifPresent(erreurs::add);
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        FormulairePublieVue publie = formulaire.orElseThrow();
        EvenementPatient evenement = new EvenementPatient(new EvenementId(services.generateur().nouveau()), locataire,
                new EvenementPatient.Contexte(new PatientRef(commande.patient()), new FormulaireRef(publie.id(), publie.version()),
                        new InstallationRef(saisie.installation().orElseThrow()), saisie.moment().orElseThrow()),
                retenues(saisie.valeurs()), new Signature(commande.auteur(), services.horloge().maintenant()));
        return services.uniteDeTravail().executer(() -> {
            evenements.ajouter(evenement);
            services.signalement().signaler(evenement);
            return evenement.id();
        });
    }

    private Optional<ErreurChamp> erreurInstallation(LocataireId locataire, SaisieEvenementVue saisie) {
        boolean estAdmise = saisie.installation().map(Object::toString).filter(id -> voisins.portee().autorise(PermissionEvenement.SAISIR.code(), id)
                && voisins.installations().installation(locataire, id).isPresent()).isPresent();
        return estAdmise ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_HORS_PORTEE));
    }

    private Optional<ErreurChamp> erreurMoment(SaisieEvenementVue saisie) {
        if (saisie.moment().isEmpty()) {
            return Optional.of(new ErreurChamp("moment", MOMENT_REQUIS));
        }
        return saisie.moment().get().toLocalDate().isAfter(services.horloge().aujourdhui())
                ? Optional.of(new ErreurChamp("moment", MOMENT_FUTUR)) : Optional.empty();
    }

    /** Valeurs non vides, normalisées (espaces de bord retirés) : un champ facultatif laissé vide n'est pas retenu. */
    private static Map<String, String> retenues(Map<String, String> valeurs) {
        return valeurs.entrySet().stream().filter(entree -> !entree.getValue().isBlank())
                .collect(Collectors.toMap(Map.Entry::getKey, entree -> entree.getValue().strip()));
    }
}

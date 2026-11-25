package ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.DeclarerDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.vue.SaisieDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaDeclare;
import ca.vinaitsolution.pci.mortalite.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Déclare le décès d'un patient (ST-22, règle 1, CA-1) : patient du tenant (404), installation du tenant dans la portée, date non
 * future, cause bornée, imputabilité connue ; toutes les erreurs de champ ensemble ; un second décès actif est refusé (H-2).
 */
public class DeclarerDecesGestionnaire {

    static final String INSTALLATION_REQUISE = "mortalite.installation-requise";
    static final String INSTALLATION_HORS_PORTEE = "mortalite.installation-hors-portee";
    static final String DATE_REQUISE = "mortalite.date-requise";
    static final String DATE_FUTURE = "mortalite.date-future";
    static final String IMPUTABILITE_REQUISE = "mortalite.imputabilite-requise";
    static final String IMPUTABILITE_INCONNUE = "mortalite.imputabilite-inconnue";

    private final DecesRepository deces;
    private final Voisins voisins;
    private final Services services;

    /** Ports des modules voisins et portée de l'utilisateur. */
    public record Voisins(RepertoirePatients patients, RepertoireInstallations installations, PorteeUtilisateur portee) {
    }

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public DeclarerDecesGestionnaire(DecesRepository deces, Voisins voisins, Services services) {
        this.deces = deces;
        this.voisins = voisins;
        this.services = services;
    }

    public DecesId traiter(DeclarerDecesCommande commande) {
        LocataireId locataire = commande.locataire();
        if (!voisins.patients().existe(locataire, commande.patient().toString())) {
            throw new PatientInconnu();
        }
        SaisieDecesVue saisie = commande.saisie();
        List<ErreurChamp> erreurs = Stream.of(erreurInstallation(locataire, saisie), erreurDate(saisie), erreurCause(saisie),
                erreurImputabilite(saisie)).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        PatientRef patient = new PatientRef(commande.patient());
        if (deces.actif(locataire, patient).isPresent()) {
            throw new DecesDejaDeclare();
        }
        Deces declare = Deces.declarer(new Deces.Identite(new DecesId(services.generateur().nouveau()), locataire, patient),
                new Deces.Constat(new InstallationRef(saisie.installation().orElseThrow()), saisie.date().orElseThrow(),
                        new Cause(saisie.cause().orElseThrow()), Imputabilite.parNom(saisie.imputabilite().orElseThrow()).orElseThrow()),
                new Signature(commande.auteur(), services.horloge().maintenant()));
        deces.ajouter(declare);
        return declare.id();
    }

    private Optional<ErreurChamp> erreurInstallation(LocataireId locataire, SaisieDecesVue saisie) {
        if (saisie.installation().isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_REQUISE));
        }
        String installation = saisie.installation().get().toString();
        boolean estAdmise = voisins.portee().autorise(PermissionMortalite.DECLARER.code(), installation)
                && voisins.installations().installation(locataire, installation).isPresent();
        return estAdmise ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_HORS_PORTEE));
    }

    private Optional<ErreurChamp> erreurDate(SaisieDecesVue saisie) {
        if (saisie.date().isEmpty()) {
            return Optional.of(new ErreurChamp("date", DATE_REQUISE));
        }
        return saisie.date().get().isAfter(services.horloge().aujourdhui())
                ? Optional.of(new ErreurChamp("date", DATE_FUTURE)) : Optional.empty();
    }

    private static Optional<ErreurChamp> erreurCause(SaisieDecesVue saisie) {
        Optional<String> texte = saisie.cause().map(String::strip).filter(cause -> !cause.isEmpty());
        if (texte.isEmpty()) {
            return Optional.of(new ErreurChamp("cause", Cause.REQUISE));
        }
        return texte.get().length() > Cause.LONGUEUR_MAXIMALE ? Optional.of(new ErreurChamp("cause", Cause.TROP_LONGUE)) : Optional.empty();
    }

    private static Optional<ErreurChamp> erreurImputabilite(SaisieDecesVue saisie) {
        if (saisie.imputabilite().isEmpty()) {
            return Optional.of(new ErreurChamp("imputabilite", IMPUTABILITE_REQUISE));
        }
        return Imputabilite.parNom(saisie.imputabilite().get()).isPresent()
                ? Optional.empty() : Optional.of(new ErreurChamp("imputabilite", IMPUTABILITE_INCONNUE));
    }
}

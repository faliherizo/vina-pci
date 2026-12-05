package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.DeclarerExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.vue.SaisieExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PermissionExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Déclare une exposition (ST-03 bis, règle 1, CA-1) : patient du tenant (404), type en vigueur du catalogue désigné, installation
 * du tenant dans la portée de gestion, début non futur, chirurgien en vigueur du catalogue des chirurgiens (ST-37) ; toutes les
 * erreurs de champ ensemble.
 */
public class DeclarerExpositionGestionnaire {

    static final String TYPE_REQUIS = "exposition.type-requis";
    static final String TYPE_INCONNU = "exposition.type-inconnu";
    static final String INSTALLATION_REQUISE = "exposition.installation-requise";
    static final String INSTALLATION_HORS_PORTEE = "exposition.installation-hors-portee";
    static final String DEBUT_REQUIS = "exposition.debut-requis";
    static final String DEBUT_FUTUR = "exposition.debut-futur";
    static final String PRECISION_INVALIDE = "exposition.precision-invalide";
    static final String CHIRURGIEN_INCONNU = "exposition.chirurgien-inconnu";

    private final ExpositionRepository expositions;
    private final ParametresExpositionRepository parametres;
    private final Voisins voisins;
    private final Services services;

    /** Ports des modules voisins, catalogues désignés et portée de l'utilisateur. */
    public record Voisins(RepertoirePatients patients, RepertoireInstallations installations, Catalogues catalogues, PorteeUtilisateur portee) {
    }

    /** Catalogues désignés par le tenant : types d'exposition (ST-03 bis) et chirurgiens (ST-37). */
    public record Catalogues(ValeursExpositionGestionnaire valeurs, ChirurgiensGestionnaire chirurgiens) {
    }

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public DeclarerExpositionGestionnaire(ExpositionRepository expositions, ParametresExpositionRepository parametres, Voisins voisins,
                                          Services services) {
        this.expositions = expositions;
        this.parametres = parametres;
        this.voisins = voisins;
        this.services = services;
    }

    public ExpositionId traiter(DeclarerExpositionCommande commande) {
        LocataireId locataire = commande.locataire();
        if (!voisins.patients().existe(locataire, commande.patient().toString())) {
            throw new PatientInconnu();
        }
        SaisieExpositionVue saisie = commande.saisie();
        Optional<String> chirurgien = saisie.precisions().chirurgien()
                .flatMap(valeur -> voisins.catalogues().chirurgiens().codeEnVigueur(locataire, valeur));
        List<ErreurChamp> erreurs = Stream.of(erreurType(locataire, saisie), erreurInstallation(locataire, saisie), erreurDebut(saisie),
                        erreurChirurgien(saisie, chirurgien),
                        erreurPrecision("typeChirurgie", saisie.precisions().typeChirurgie(), PrecisionsIntervention.CODE_MAXIMAL))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        Exposition exposition = Exposition.declarer(new Exposition.Identite(new ExpositionId(services.generateur().nouveau()), locataire),
                new Exposition.Declaration(new PatientRef(commande.patient()), new ValeurRef(saisie.type().orElseThrow()),
                        new InstallationRef(saisie.installation().orElseThrow()), saisie.debut().orElseThrow(),
                        new Exposition.Origine(Provenance.SAISIE, new Signature(commande.auteur(), services.horloge().maintenant()))));
        exposition.preciser(new PrecisionsIntervention(chirurgien.map(PrecisionsIntervention.Chirurgien::new),
                texte(saisie.precisions().typeChirurgie())));
        expositions.ajouter(exposition);
        return exposition.id();
    }

    /** ST-37 : un chirurgien choisi doit être une valeur en vigueur du catalogue désigné ; aucun nom n'est accepté du client. */
    private static Optional<ErreurChamp> erreurChirurgien(SaisieExpositionVue saisie, Optional<String> code) {
        return saisie.precisions().chirurgien().isPresent() && code.isEmpty()
                ? Optional.of(new ErreurChamp("chirurgienId", CHIRURGIEN_INCONNU)) : Optional.empty();
    }

    private static Optional<String> texte(Optional<String> valeur) {
        return valeur.map(String::trim).filter(texte -> !texte.isEmpty());
    }

    private static Optional<ErreurChamp> erreurPrecision(String champ, Optional<String> valeur, int longueur) {
        return texte(valeur).filter(texte -> texte.length() > longueur).map(texte -> new ErreurChamp(champ, PRECISION_INVALIDE));
    }

    private Optional<ErreurChamp> erreurType(LocataireId locataire, SaisieExpositionVue saisie) {
        if (saisie.type().isEmpty()) {
            return Optional.of(new ErreurChamp("typeId", TYPE_REQUIS));
        }
        return voisins.catalogues().valeurs().enVigueur(locataire, parametres.charger(locataire).types()).contains(saisie.type().get())
                ? Optional.empty() : Optional.of(new ErreurChamp("typeId", TYPE_INCONNU));
    }

    private Optional<ErreurChamp> erreurInstallation(LocataireId locataire, SaisieExpositionVue saisie) {
        if (saisie.installation().isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_REQUISE));
        }
        String installation = saisie.installation().get().toString();
        boolean estAdmise = voisins.portee().autorise(PermissionExposition.GERER.code(), installation)
                && voisins.installations().installation(locataire, installation).isPresent();
        return estAdmise ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_HORS_PORTEE));
    }

    private Optional<ErreurChamp> erreurDebut(SaisieExpositionVue saisie) {
        if (saisie.debut().isEmpty()) {
            return Optional.of(new ErreurChamp("debut", DEBUT_REQUIS));
        }
        return saisie.debut().get().toLocalDate().isAfter(services.horloge().aujourdhui())
                ? Optional.of(new ErreurChamp("debut", DEBUT_FUTUR)) : Optional.empty();
    }
}

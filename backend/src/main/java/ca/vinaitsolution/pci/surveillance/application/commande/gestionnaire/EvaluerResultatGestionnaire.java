package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.application.commande.EvaluerResultatCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.EvaluationId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Évalue un résultat reçu contre chaque définition publiée (ST-03, règles 3, 8 et 9 ; EF-001) : version applicable à la date du
 * prélèvement, évaluation tracée, au plus un cas (ST-02 : jamais décidé ici) par définition et par résultat.
 */
public class EvaluerResultatGestionnaire {

    private final DefinitionRepository definitions;
    private final Journal journal;
    private final FaitsResultatGestionnaire faits;
    private final Services services;

    /** Où tracer : cas candidats et évaluations. */
    public record Journal(CasRepository cas, EvaluationRepository evaluations) {
    }

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge, AcquisitionCasGestionnaire acquisition) {
    }

    public EvaluerResultatGestionnaire(DefinitionRepository definitions, Journal journal, FaitsResultatGestionnaire faits,
                                       Services services) {
        this.definitions = definitions;
        this.journal = journal;
        this.faits = faits;
        this.services = services;
    }

    public void traiter(EvaluerResultatCommande commande) {
        LocataireId locataire = commande.locataire();
        ResultatHistoriqueVue resultat = commande.resultat();
        Optional<SejourRefVue> sejour = faits.sejour(locataire, resultat);
        FaitsResultat constats = faits.faits(locataire, resultat, sejour);
        Sujet sujet = new Sujet(new PatientRef(resultat.patient()),
                sejour.map(trouve -> new InstallationRef(trouve.installationId())), resultat.preleveLe().toLocalDate(),
                services.acquisition().pourResultat(locataire, sejour, resultat.preleveLe()),
                sejour.map(SejourRefVue::id).map(SejourRef::new));
        for (Definition definition : definitions.publiees(locataire)) {
            definition.versionApplicable(sujet.debut())
                    .ifPresent(version -> evaluer(definition, version, constats, sujet));
        }
    }

    /** Patient, installation du séjour s'il est connu, date du prélèvement (début d'un cas détecté), acquisition et séjour. */
    private record Sujet(PatientRef patient, Optional<InstallationRef> installation, LocalDate debut, AcquisitionCas acquisition,
                         Optional<SejourRef> sejour) {
    }

    private void evaluer(Definition definition, Version version, FaitsResultat constats, Sujet sujet) {
        Evaluation.Application application = new Evaluation.Application(definition.id(), version.numero(), constats.resultat());
        boolean estSatisfaite = version.criteres().sontSatisfaits(constats);
        journal.evaluations().ajouter(definition.locataire(), new Evaluation(new EvaluationId(services.generateur().nouveau()),
                application, estSatisfaite, version.criteres().satisfaits(constats), services.horloge().maintenant()));
        if (estSatisfaite && !journal.cas().existe(definition.locataire(), definition.id(), constats.resultat())) {
            journal.cas().ajouter(Cas.detecter(new Cas.Identite(new CasId(services.generateur().nouveau()), definition.locataire(),
                    sujet.patient()), new ConstatCas(definition.identite().programme(), sujet.installation(), sujet.debut(),
                    sujet.acquisition(), sujet.sejour()),
                    application, services.horloge().maintenant()));
        }
    }
}

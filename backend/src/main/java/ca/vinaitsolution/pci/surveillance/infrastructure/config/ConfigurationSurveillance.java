package ca.vinaitsolution.pci.surveillance.infrastructure.config;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ComparaisonJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ImporterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.TraductionJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.JeuDefinitionsReference;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ConsulterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ContexteCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ControleSaisieCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CorrigerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeciderCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeclarerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ReprendreCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirReglesWorkflowGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerCataloguesWorkflowGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ValeursDesigneesGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur.SurveillanceLectureAdaptateur;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.DecisionCasDepot;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CreerDefinitionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerParametresSurveillanceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.EvaluerResultatGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FabriqueCriteresGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirSeuilNosocomialGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FaitsResultatGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireSeuilNosocomialGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.PublierVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.RedigerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireParametresSurveillanceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerDefinitionsGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.SimulerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationSurveillance {

    @Bean
    FabriqueCriteresGestionnaire fabriqueCriteresGestionnaire(CataloguesLaboratoire laboratoire, ValeursCatalogue catalogues,
                                                              RepertoireExpositions expositions) {
        return new FabriqueCriteresGestionnaire(laboratoire, catalogues, expositions);
    }

    @Bean
    FaitsResultatGestionnaire faitsResultatGestionnaire(RepertoireSejours sejours, RepertoireExpositions expositions) {
        return new FaitsResultatGestionnaire(sejours, expositions);
    }

    @Bean
    CreerDefinitionGestionnaire creerDefinitionGestionnaire(DefinitionRepository definitions,
                                                            ParametresSurveillanceRepository parametres,
                                                            ValeursCatalogue catalogues, GenerateurIdentifiant generateur) {
        return new CreerDefinitionGestionnaire(definitions, parametres, catalogues, generateur);
    }

    @Bean
    RedigerVersionGestionnaire redigerVersionGestionnaire(DefinitionRepository definitions, FabriqueCriteresGestionnaire fabrique) {
        return new RedigerVersionGestionnaire(definitions, fabrique);
    }

    @Bean
    TraductionJeuReferenceGestionnaire traductionJeuReferenceGestionnaire(ValeursCatalogue catalogues,
            CataloguesLaboratoire laboratoire, RepertoireExpositions expositions, ParametresSurveillanceRepository parametres) {
        return new TraductionJeuReferenceGestionnaire(catalogues, laboratoire, expositions, parametres);
    }

    @Bean
    ComparaisonJeuReferenceGestionnaire comparaisonJeuReferenceGestionnaire(JeuDefinitionsReference jeu,
            TraductionJeuReferenceGestionnaire traduction, SurveillanceLecture lecture) {
        return new ComparaisonJeuReferenceGestionnaire(jeu, traduction, lecture);
    }

    @Bean
    ConsulterJeuReferenceGestionnaire consulterJeuReferenceGestionnaire(ComparaisonJeuReferenceGestionnaire comparaison) {
        return new ConsulterJeuReferenceGestionnaire(comparaison);
    }

    @Bean
    ImporterJeuReferenceGestionnaire importerJeuReferenceGestionnaire(ComparaisonJeuReferenceGestionnaire comparaison,
            CreerDefinitionGestionnaire creation, RedigerVersionGestionnaire redaction) {
        return new ImporterJeuReferenceGestionnaire(comparaison, creation, redaction);
    }

    @Bean
    PublierVersionGestionnaire publierVersionGestionnaire(DefinitionRepository definitions, Horloge horloge) {
        return new PublierVersionGestionnaire(definitions, horloge);
    }

    @Bean
    EvaluerResultatGestionnaire.Journal journalEvaluation(CasRepository cas, EvaluationRepository evaluations) {
        return new EvaluerResultatGestionnaire.Journal(cas, evaluations);
    }

    @Bean
    AcquisitionCasGestionnaire acquisitionCasGestionnaire(ParametresSurveillanceRepository parametres, RepertoireSejours sejours) {
        return new AcquisitionCasGestionnaire(parametres, sejours);
    }

    @Bean
    EvaluerResultatGestionnaire.Services servicesEvaluation(GenerateurIdentifiant generateur, Horloge horloge,
                                                            AcquisitionCasGestionnaire acquisition) {
        return new EvaluerResultatGestionnaire.Services(generateur, horloge, acquisition);
    }

    @Bean
    EvaluerResultatGestionnaire evaluerResultatGestionnaire(DefinitionRepository definitions,
                                                            EvaluerResultatGestionnaire.Journal journal,
                                                            FaitsResultatGestionnaire faits,
                                                            EvaluerResultatGestionnaire.Services services) {
        return new EvaluerResultatGestionnaire(definitions, journal, faits, services);
    }

    @Bean
    DesignerParametresSurveillanceGestionnaire designerParametresSurveillanceGestionnaire(
            ParametresSurveillanceRepository parametres, ValeursCatalogue catalogues) {
        return new DesignerParametresSurveillanceGestionnaire(parametres, catalogues);
    }

    @Bean
    LireParametresSurveillanceGestionnaire lireParametresSurveillanceGestionnaire(ParametresSurveillanceRepository parametres,
                                                                                  ValeursCatalogue catalogues,
                                                                                  CataloguesLaboratoire laboratoire,
                                                                                  RepertoireExpositions expositions) {
        return new LireParametresSurveillanceGestionnaire(parametres, catalogues, laboratoire, expositions);
    }

    @Bean
    SimulerVersionGestionnaire simulerVersionGestionnaire(DefinitionRepository definitions, HistoriqueResultats historique,
                                                          FaitsResultatGestionnaire faits, Horloge horloge) {
        return new SimulerVersionGestionnaire(definitions, historique, faits, horloge);
    }

    @Bean
    ListerDefinitionsGestionnaire listerDefinitionsGestionnaire(SurveillanceLecture lecture) {
        return new ListerDefinitionsGestionnaire(lecture);
    }

    @Bean
    ValeursDesigneesGestionnaire valeursDesigneesGestionnaire(ValeursCatalogue catalogues) {
        return new ValeursDesigneesGestionnaire(catalogues);
    }

    @Bean
    ContexteCasGestionnaire contexteCasGestionnaire(CasRepository cas, RepertoirePatients patients,
                                                    RepertoireInstallations installations, PorteeUtilisateur portee) {
        return new ContexteCasGestionnaire(cas, patients, installations, portee);
    }

    @Bean
    ControleSaisieCasGestionnaire controleSaisieCasGestionnaire(ParametresSurveillanceRepository parametres,
                                                                ValeursDesigneesGestionnaire valeurs,
                                                                ContexteCasGestionnaire contexte, Horloge horloge) {
        return new ControleSaisieCasGestionnaire(parametres, valeurs, contexte, horloge);
    }

    @Bean
    DeclarerCasGestionnaire declarerCasGestionnaire(ContexteCasGestionnaire contexte, ControleSaisieCasGestionnaire controle,
                                                    DeclarerCasGestionnaire.Services services) {
        return new DeclarerCasGestionnaire(contexte, controle, services);
    }

    @Bean
    DeclarerCasGestionnaire.Services servicesDeclaration(GenerateurIdentifiant generateur, Horloge horloge, AcquisitionCasGestionnaire acquisition) {
        return new DeclarerCasGestionnaire.Services(generateur, horloge, acquisition);
    }

    @Bean
    ReprendreCasGestionnaire.Voisins voisinsRepriseCas(ValeursCatalogue catalogues, RepertoireInstallations installations) {
        return new ReprendreCasGestionnaire.Voisins(catalogues, installations);
    }

    @Bean
    ReprendreCasGestionnaire.Outils outilsRepriseCas(GenerateurIdentifiant generateur, Horloge horloge,
                                                     AcquisitionCasGestionnaire acquisition) {
        return new ReprendreCasGestionnaire.Outils(generateur, horloge, acquisition);
    }

    @Bean
    ReprendreCasGestionnaire reprendreCasGestionnaire(ContexteCasGestionnaire contexte, ParametresSurveillanceRepository parametres,
                                                      ReprendreCasGestionnaire.Voisins voisins, ReprendreCasGestionnaire.Outils outils) {
        return new ReprendreCasGestionnaire(contexte, parametres, voisins, outils);
    }

    @Bean
    CorrigerCasGestionnaire corrigerCasGestionnaire(ContexteCasGestionnaire contexte, ControleSaisieCasGestionnaire controle) {
        return new CorrigerCasGestionnaire(contexte, controle);
    }

    @Bean
    DeciderCasGestionnaire.Services servicesDecision(GenerateurIdentifiant generateur, Horloge horloge, PublicateurEvenements publicateur) {
        return new DeciderCasGestionnaire.Services(generateur, horloge, publicateur);
    }

    @Bean
    DeciderCasGestionnaire deciderCasGestionnaire(ContexteCasGestionnaire contexte, ParametresSurveillanceRepository parametres,
                                                  ValeursDesigneesGestionnaire valeurs, DeciderCasGestionnaire.Services services) {
        return new DeciderCasGestionnaire(contexte, parametres, valeurs, services);
    }

    @Bean
    DesignerCataloguesWorkflowGestionnaire designerCataloguesWorkflowGestionnaire(ParametresSurveillanceRepository parametres,
                                                                                  ValeursDesigneesGestionnaire valeurs) {
        return new DesignerCataloguesWorkflowGestionnaire(parametres, valeurs);
    }

    @Bean
    DefinirReglesWorkflowGestionnaire definirReglesWorkflowGestionnaire(ParametresSurveillanceRepository parametres,
                                                                        ValeursDesigneesGestionnaire valeurs) {
        return new DefinirReglesWorkflowGestionnaire(parametres, valeurs);
    }

    @Bean
    LireCasGestionnaire lireCasGestionnaire(SurveillanceLecture lecture, PorteeUtilisateur portee) {
        return new LireCasGestionnaire(lecture, portee);
    }

    @Bean
    SurveillanceLectureAdaptateur.DepotsCas depotsCas(CasDepot cas, DecisionCasDepot decisions) {
        return new SurveillanceLectureAdaptateur.DepotsCas(cas, decisions);
    }

    @Bean
    ListerCasGestionnaire listerCasGestionnaire(SurveillanceLecture lecture, PorteeUtilisateur portee,
                                                EquivalencesPatients equivalences) {
        return new ListerCasGestionnaire(lecture, portee, equivalences);
    }

    @Bean
    DefinirSeuilNosocomialGestionnaire definirSeuilNosocomialGestionnaire(ParametresSurveillanceRepository parametres) {
        return new DefinirSeuilNosocomialGestionnaire(parametres);
    }

    @Bean
    LireSeuilNosocomialGestionnaire lireSeuilNosocomialGestionnaire(ParametresSurveillanceRepository parametres) {
        return new LireSeuilNosocomialGestionnaire(parametres);
    }
}

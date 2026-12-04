package ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.CreerPatientCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.CreerPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.requete.ConsulterPatientRequete;
import ca.vinaitsolution.pci.patient.application.requete.RechercherPatientsRequete;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.ConsulterPatientGestionnaire;
import ca.vinaitsolution.pci.patient.application.requete.gestionnaire.RechercherPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.service.ResolutionSurvivant;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémente le port publié en déléguant aux cas d'utilisation du module (recherche par empreinte, création). Un identifiant d'un
 * dossier absorbé se rapproche du survivant final (ST-38, ADR 0041).
 */
@Component
public class RepertoirePatientsAdaptateur implements RepertoirePatients {

    /** Deux résultats suffisent à constater une ambiguïté (ST-01, règle 4). */
    static final int AMBIGUITE = 2;

    private final RechercherPatientsGestionnaire recherche;
    private final CreerPatientGestionnaire creation;
    private final ConsulterPatientGestionnaire consultation;
    private final ResolutionSurvivant resolution;

    public RepertoirePatientsAdaptateur(RechercherPatientsGestionnaire recherche, CreerPatientGestionnaire creation,
                                        ConsulterPatientGestionnaire consultation, FusionRepository fusions) {
        this.recherche = recherche;
        this.creation = creation;
        this.consultation = consultation;
        this.resolution = new ResolutionSurvivant(fusions);
    }

    @Override
    public boolean existe(LocataireId locataire, String patientId) {
        return consultation.traiter(new ConsulterPatientRequete(locataire, new PatientId(UUID.fromString(patientId))))
                .isPresent();
    }

    @Override
    public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
        CriteresRecherchePatients criteres = new CriteresRecherchePatients(Optional.empty(), Optional.empty(),
                Optional.of(new CriteresRecherchePatients.Identifiant(codeType, valeur)),
                new CriteresRecherchePatients.Page(new Pagination(1, AMBIGUITE), new Tri<>(ChampTriPatient.CREATION, false),
                        CriteresRecherchePatients.Perimetre.AVEC_ABSORBES));
        return recherche.traiter(new RechercherPatientsRequete(locataire, criteres)).elements().stream()
                .map(patient -> resolution.survivant(locataire, new PatientId(patient.id())).valeur().toString()).distinct().toList();
    }

    @Override
    public String inscrire(LocataireId locataire, PatientSourceVue patient) {
        return creation.traiter(new CreerPatientCommande(locataire, patient.nom(), patient.prenom(), patient.dateNaissance(),
                patient.identifiants().stream().map(identifiant -> new CreerPatientCommande.Identifiant(identifiant.codeType(),
                        identifiant.installationId().map(UUID::fromString), identifiant.valeur())).toList(),
                patient.sexe().map(sexe -> new CreerPatientCommande.Transmis(sexe.systemeSource(), sexe.code()))))
                .valeur().toString();
    }
}

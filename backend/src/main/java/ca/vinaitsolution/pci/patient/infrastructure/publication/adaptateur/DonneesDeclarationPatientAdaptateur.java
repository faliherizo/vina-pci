package ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.patient.application.validator.SexeValidator;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.IdentifiantPatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.PatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Données d'une déclaration externe (ST-07 c, A-15) : lues et déchiffrées au moment de l'envoi, sous la RLS du tenant, jamais
 * conservées. Le code du sexe est celui de la valeur du catalogue désigné.
 */
@Component
public class DonneesDeclarationPatientAdaptateur implements DonneesDeclarationPatient {

    private final Lignes lignes;
    private final PorteeLocataire portee;
    private final ChiffrementIdentifiants chiffrement;
    private final Referentiel referentiel;

    /** Désignation du catalogue des sexes et valeurs de ce catalogue (module référentiel). */
    public record Referentiel(DesignationsCatalogues designations, ValeursCatalogue valeurs) {
    }

    /** Patients et identifiants du module, lus dans le tenant. */
    public record Lignes(PatientDepot patients, IdentifiantPatientDepot identifiants) {
    }

    public DonneesDeclarationPatientAdaptateur(Lignes lignes, PorteeLocataire portee, ChiffrementIdentifiants chiffrement,
                                               Referentiel referentiel) {
        this.lignes = lignes;
        this.portee = portee;
        this.chiffrement = chiffrement;
        this.referentiel = referentiel;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DonneesDeclarationVue> donnees(LocataireId locataire, String patientId, Optional<String> installationId) {
        portee.appliquer(locataire);
        UUID patient = UUID.fromString(patientId);
        Optional<UUID> installation = installationId.map(UUID::fromString);
        return lignes.patients().findById(new PatientJpa.Cle(locataire.valeur(), patient))
                .map(fiche -> new DonneesDeclarationVue(installation.flatMap(lieu -> dossier(locataire, patient, lieu)), fiche.dateNaissance(),
                        Optional.ofNullable(fiche.sexeId()).flatMap(sexe -> code(locataire, sexe))));
    }

    private Optional<String> dossier(LocataireId locataire, UUID patient, UUID installation) {
        return lignes.identifiants().findFirstByLocataireIdAndPatientIdAndInstallationIdOrderByCreeLeAscIdAsc(locataire.valeur(), patient,
                        installation)
                .map(ligne -> chiffrement.dechiffrer(locataire, new TypeIdentifiantRef(ligne.typeIdentifiantId()),
                        PatientVueMappeur.chiffree(ligne.valeurChiffree())));
    }

    private Optional<String> code(LocataireId locataire, UUID sexe) {
        return referentiel.designations().designe(locataire, SexeValidator.ROLE_SEXE)
                .flatMap(catalogue -> referentiel.valeurs().valeurs(locataire, catalogue.toString()).stream()
                        .filter(valeur -> valeur.id().equals(sexe)).map(ValeurCatalogueVue::code).findFirst());
    }
}

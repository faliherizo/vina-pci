package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.entite.IdentifiantPatient;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.exception.IdentifiantDejaAttribue;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.enregistrement.IdentifiantPatientEnregistrement;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.enregistrement.PatientEnregistrement;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientPersistanceMappeur;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.sql.PatientSql;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Écrit le patient et ses identifiants dans une transaction ; l'unicité des valeurs est garantie par un index. */
@Repository
public class PatientRepositoryAdaptateur implements PatientRepository {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public PatientRepositoryAdaptateur(JdbcClient jdbc, PorteeLocataire portee, ChiffrementNoms noms) {
        this.jdbc = jdbc;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional
    public void ajouter(Patient patient) {
        portee.appliquer(patient.locataire());
        PatientEnregistrement ligne = PatientPersistanceMappeur.patient(patient,
                noms.proteger(patient.locataire(), patient.id(), patient.etatCivil().nom()));
        jdbc.sql(PatientSql.INSERTION_PATIENT)
                .param("locataire", ligne.locataireId()).param("id", ligne.id()).param("nomChiffre", ligne.nomChiffre())
                .param("prenomChiffre", ligne.prenomChiffre()).param("empreinteNom", ligne.empreinteNom())
                .param("dateNaissance", ligne.dateNaissance()).param("etat", ligne.etatIdentite())
                .param("sexe", ligne.sexeId())
                .update();
        patient.identifiants().forEach(identifiant -> ajouter(ligne.locataireId(), ligne.id(), identifiant));
    }

    private void ajouter(UUID locataire, UUID patient, IdentifiantPatient identifiant) {
        IdentifiantPatientEnregistrement ligne = PatientPersistanceMappeur.identifiant(identifiant);
        try {
            jdbc.sql(PatientSql.INSERTION_IDENTIFIANT)
                    .param("locataire", locataire).param("id", ligne.id()).param("patient", patient)
                    .param("type", ligne.typeIdentifiantId()).param("installation", ligne.installationId())
                    .param("valeur", ligne.protection().valeurChiffree())
                    .param("empreinte", ligne.protection().empreinte())
                    .param("longueur", ligne.protection().longueur())
                    .param("suffixe", ligne.protection().suffixeVisible()).param("unique", ligne.estUnique())
                    .update();
        } catch (DuplicateKeyException exception) {
            throw traduire(exception);
        }
    }

    private static RuntimeException traduire(DuplicateKeyException exception) {
        boolean valeurDejaPrise = String.valueOf(exception.getMessage()).contains(PatientSql.INDEX_VALEUR_UNIQUE);
        return valeurDejaPrise ? new IdentifiantDejaAttribue() : exception;
    }
}

package ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantMasqueVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurMasquee;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lignes SQL → vues ; le masque est recalculé à partir de la longueur et du suffixe, jamais de la valeur. */
public final class PatientVueMappeur {

    private PatientVueMappeur() {
    }

    public static PatientResumeVue resume(ResultSet ligne, LocataireId locataire, ChiffrementNoms noms) throws SQLException {
        NomPatient nom = nom(ligne, locataire, noms);
        return new PatientResumeVue(ligne.getObject("id", UUID.class), nom.nom(), nom.prenom(),
                ligne.getObject("date_naissance", LocalDate.class), ligne.getString("etat_identite"));
    }

    /** Fiche sans ses identifiants, lus par une seconde requête. */
    public static PatientVue fiche(ResultSet ligne, LocataireId locataire, ChiffrementNoms noms) throws SQLException {
        PatientResumeVue patient = resume(ligne, locataire, noms);
        return new PatientVue(patient.id(), patient.nom(), patient.prenom(), patient.dateNaissance(), patient.etatIdentite(), List.of(),
                Optional.ofNullable(ligne.getObject("sexe_id", UUID.class)));
    }

    public static PatientVue avecIdentifiants(PatientVue fiche, List<IdentifiantMasqueVue> identifiants) {
        return new PatientVue(fiche.id(), fiche.nom(), fiche.prenom(), fiche.dateNaissance(), fiche.etatIdentite(), identifiants,
                fiche.sexeId());
    }

    public static IdentifiantMasqueVue identifiant(ResultSet ligne) throws SQLException {
        ValeurMasquee masque = new ValeurMasquee(ligne.getInt("longueur"), ligne.getString("suffixe_visible"));
        return new IdentifiantMasqueVue(ligne.getObject("id", UUID.class),
                ligne.getObject("type_identifiant_id", UUID.class),
                Optional.ofNullable(ligne.getObject("installation_id", UUID.class)), masque.afficher());
    }

    /**
     * Nom déchiffré (ADR 0040). Une ligne écrite avant le chiffrement garde son nom en clair jusqu'au passage de la migration
     * planifiée ({@code ChiffrementNomsPlanifieAdaptateur}) : elle est lue telle quelle d'ici là.
     */
    public static NomPatient nom(ResultSet ligne, LocataireId locataire, ChiffrementNoms noms) throws SQLException {
        byte[] nomChiffre = ligne.getBytes("nom_chiffre");
        if (nomChiffre == null) {
            return new NomPatient(ligne.getString("nom"), ligne.getString("prenom"));
        }
        Base64.Encoder base64 = Base64.getEncoder();
        return noms.devoiler(locataire, new PatientId(ligne.getObject("id", UUID.class)),
                new ValeurChiffree(base64.encodeToString(nomChiffre)),
                new ValeurChiffree(base64.encodeToString(ligne.getBytes("prenom_chiffre"))));
    }

    public static IdentifiantProtegeVue protege(ResultSet ligne) throws SQLException {
        return new IdentifiantProtegeVue(new TypeIdentifiantRef(ligne.getObject("type_identifiant_id", UUID.class)),
                new ValeurChiffree(Base64.getEncoder().encodeToString(ligne.getBytes("valeur_chiffree"))));
    }
}

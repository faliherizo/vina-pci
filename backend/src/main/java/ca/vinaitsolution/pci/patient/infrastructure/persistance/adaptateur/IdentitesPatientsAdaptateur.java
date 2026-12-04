package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.sql.PatientLectureSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Identités des patients d'un export nominatif (ST-08), bornées ; triées par nom après déchiffrement (ADR 0040). */
@Repository
public class IdentitesPatientsAdaptateur implements IdentitesPatients {

    /** Ordre d'export stable : nom normalisé, prénom normalisé, identifiant. */
    private static final Comparator<IdentiteVue> ORDRE = Comparator
            .comparing((IdentiteVue identite) -> NomPatient.normaliser(identite.nom()))
            .thenComparing(identite -> NomPatient.normaliser(identite.prenom()))
            .thenComparing(IdentiteVue::id);

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public IdentitesPatientsAdaptateur(JdbcClient jdbc, PorteeLocataire portee, ChiffrementNoms noms) {
        this.jdbc = jdbc;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IdentiteVue> identites(LocataireId locataire, Set<String> patients) {
        portee.appliquer(locataire);
        if (patients.isEmpty()) {
            return List.of();
        }
        return jdbc.sql(PatientLectureSql.IDENTITES).param("locataire", locataire.valeur())
                .param("patients", patients.stream().map(UUID::fromString).limit(BORNE).toList()).param("borne", BORNE)
                .query((ligne, rang) -> identite(ligne, locataire)).list().stream().sorted(ORDRE).toList();
    }

    private IdentiteVue identite(ResultSet ligne, LocataireId locataire) throws SQLException {
        NomPatient nom = PatientVueMappeur.nom(ligne, locataire, noms);
        return new IdentiteVue(ligne.getObject("id", UUID.class), nom.nom(), nom.prenom(),
                ligne.getObject("date_naissance", LocalDate.class));
    }
}

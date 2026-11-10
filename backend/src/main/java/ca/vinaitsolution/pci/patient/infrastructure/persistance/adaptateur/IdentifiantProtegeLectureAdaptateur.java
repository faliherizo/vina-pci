package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantPatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.sql.PatientLectureSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Valeur chiffrée d'un identifiant ; l'identifiant doit appartenir au patient indiqué, dans le tenant. */
@Repository
public class IdentifiantProtegeLectureAdaptateur implements IdentifiantProtegeLecture {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public IdentifiantProtegeLectureAdaptateur(JdbcClient jdbc, PorteeLocataire portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IdentifiantProtegeVue> lire(LocataireId locataire, PatientId patient,
                                                IdentifiantPatientId identifiant) {
        portee.appliquer(locataire);
        return jdbc.sql(PatientLectureSql.IDENTIFIANT_PROTEGE)
                .param("locataire", locataire.valeur()).param("patient", patient.valeur())
                .param("id", identifiant.valeur())
                .query((ligne, rang) -> PatientVueMappeur.protege(ligne)).optional();
    }
}

package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.sql.DiagnosticsPatientsSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Cas des patients publiés au module mortalite (ST-22), en JdbcClient sous RLS. */
@Repository
public class DiagnosticsPatientsAdaptateur implements DiagnosticsPatients {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public DiagnosticsPatientsAdaptateur(JdbcClient jdbc, PorteeLocataire portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasPatientVue> cas(LocataireId locataire, Set<UUID> patients, Periode periode, int borne) {
        if (patients.isEmpty()) {
            return List.of();
        }
        portee.appliquer(locataire);
        return jdbc.sql(DiagnosticsPatientsSql.CAS).param("locataire", locataire.valeur()).param("patients", patients)
                .param("debut", periode.debut()).param("fin", periode.fin()).param("borne", borne)
                .query((ligne, rang) -> new CasPatientVue(ligne.getObject("id", UUID.class), ligne.getObject("patient_id", UUID.class),
                        ligne.getObject("programme_id", UUID.class), ligne.getObject("debut", LocalDate.class), ligne.getString("acquisition")))
                .list();
    }
}

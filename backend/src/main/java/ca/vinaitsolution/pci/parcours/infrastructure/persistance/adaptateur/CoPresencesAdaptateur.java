package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.vue.CoPresenceVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.sql.CoPresencesSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Co-présences lues dans la portée du tenant (RLS), bornées à {@link ReferentielBorne#MAXIMUM} lignes. */
@Component
public class CoPresencesAdaptateur implements CoPresences {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public CoPresencesAdaptateur(JdbcClient jdbc, PorteeLocataire portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    @ReferentielBorne
    public List<CoPresenceVue> coPresences(LocataireId locataire, String patientIndex, Periode periode) {
        portee.appliquer(locataire);
        return jdbc.sql(CoPresencesSql.CO_PRESENCES).param("locataire", locataire.valeur()).param("patient", UUID.fromString(patientIndex))
                .param("debut", periode.debut()).param("fin", periode.fin()).param("limite", ReferentielBorne.MAXIMUM)
                .query((ligne, rang) -> new CoPresenceVue(ligne.getObject("patient_id", UUID.class),
                        ligne.getObject("installation_id", UUID.class), ligne.getObject("unite_id", UUID.class),
                        ligne.getTimestamp("debut").toLocalDateTime(), ligne.getTimestamp("fin").toLocalDateTime())).list();
    }
}

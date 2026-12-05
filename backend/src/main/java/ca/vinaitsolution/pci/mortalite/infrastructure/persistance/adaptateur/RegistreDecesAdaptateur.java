package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot.DecesDepot;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.mappeur.DecesPersistanceMappeur;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.sql.DecesSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Lecture des décès actifs (ST-22) en projection {@link DecesVue}, sous RLS. */
@Repository
public class RegistreDecesAdaptateur implements RegistreDeces {

    private final DecesDepot depot;
    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public RegistreDecesAdaptateur(DecesDepot depot, JdbcClient jdbc, PorteeLocataire portee) {
        this.depot = depot;
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DecesVue> decesActif(LocataireId locataire, List<PatientRef> dossiers) {
        portee.appliquer(locataire);
        List<DecesJpa> actifs = depot.findByLocataireIdAndPatientIdInAndRetireLeIsNull(locataire.valeur(),
                dossiers.stream().map(PatientRef::valeur).toList());
        return dossiers.stream().flatMap(dossier -> actifs.stream().filter(deces -> deces.getPatientId().equals(dossier.valeur())))
                .findFirst().map(DecesPersistanceMappeur::vue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DecesVue> periode(LocataireId locataire, PeriodeDecesVue periode, int borne) {
        if (periode.installations().filter(Set::isEmpty).isPresent()) {
            return List.of();
        }
        portee.appliquer(locataire);
        String filtre = periode.installations().map(installations -> DecesSql.INSTALLATIONS).orElse("");
        JdbcClient.StatementSpec requete = jdbc.sql(DecesSql.PERIODE + filtre + DecesSql.ORDONNER).param("locataire", locataire.valeur())
                .param("debut", periode.debut()).param("fin", periode.fin()).param("borne", borne);
        return periode.installations().map(installations -> requete.param("installations", installations)).orElse(requete)
                .query((ligne, rang) -> vue(ligne)).list();
    }

    private static DecesVue vue(ResultSet ligne) throws SQLException {
        Timestamp modifieLe = ligne.getTimestamp("modifie_le");
        return new DecesVue(ligne.getObject("id", UUID.class), ligne.getObject("patient_id", UUID.class),
                new DecesVue.Constat(ligne.getObject("installation_id", UUID.class), ligne.getObject("date_deces", LocalDate.class),
                        Optional.ofNullable(ligne.getString("cause")), ligne.getString("imputabilite")),
                new DecesVue.Declaration(ligne.getString("declare_par"), ligne.getTimestamp("declare_le").toInstant()),
                DecesPersistanceMappeur.origine(new DecesPersistanceMappeur.Provenances(ligne.getString("origine_date"),
                        ligne.getString("origine_cause"), ligne.getObject("date_saisie_remplacee", LocalDate.class)),
                        ligne.getString("modifie_par"), modifieLe == null ? null : modifieLe.toInstant()));
    }
}

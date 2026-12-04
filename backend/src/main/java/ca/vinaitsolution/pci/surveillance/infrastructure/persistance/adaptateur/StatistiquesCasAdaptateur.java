package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.sql.StatistiquesCasSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Agrégats des cas en base (ST-08, ADR de ST-08) : filtrés par tenant, portée et période ; la RLS reste le second rideau. */
@Repository
public class StatistiquesCasAdaptateur implements StatistiquesCas {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;
    private final ParametresSurveillanceRepository parametres;

    public StatistiquesCasAdaptateur(JdbcClient jdbc, PorteeLocataire portee, ParametresSurveillanceRepository parametres) {
        this.jdbc = jdbc;
        this.portee = portee;
        this.parametres = parametres;
    }

    @Override
    @Transactional(readOnly = true)
    public long compter(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return etats(StatistiquesCasSql.COMPTER, "", new Demande(locataire, filtre, etats)).query(Long.class).single();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteSejourVue> parSejour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return etats(StatistiquesCasSql.PAR_SEJOUR, StatistiquesCasSql.GROUPER_SEJOUR, new Demande(locataire, filtre, etats))
                .query((ligne, rang) -> new CompteSejourVue(Optional.ofNullable(ligne.getObject("sejour_id", UUID.class)),
                        ligne.getLong("cas"))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteSejourJourVue> parSejourEtJour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
        portee.appliquer(locataire);
        return etats(StatistiquesCasSql.PAR_SEJOUR_ET_JOUR, StatistiquesCasSql.GROUPER_SEJOUR_ET_JOUR, new Demande(locataire, filtre, etats))
                .query((ligne, rang) -> new CompteSejourJourVue(Optional.ofNullable(ligne.getObject("sejour_id", UUID.class)),
                        ligne.getObject("debut", LocalDate.class), ligne.getLong("cas"))).list();
    }

    /** Une agrégation filtrée sur les états retenus : tenant, filtre, états (vide : tous). */
    private record Demande(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats) {
    }

    private JdbcClient.StatementSpec etats(String selection, String regroupement, Demande demande) {
        String texte = selection + filtre(demande.filtre()) + (demande.etats().isEmpty() ? "" : StatistiquesCasSql.ETATS) + regroupement;
        JdbcClient.StatementSpec requete = parametres(jdbc.sql(texte), demande.locataire(), demande.filtre());
        if (demande.etats().isEmpty()) {
            return requete;
        }
        Optional<UUID> initial = parametres.charger(demande.locataire()).workflow().regles().map(ReglesWorkflow::etatInitial)
                .map(ValeurRef::valeur);
        return requete.param("etats", demande.etats()).param("inclureSansDecision", initial.filter(demande.etats()::contains).isPresent());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteJourVue> parJour(LocataireId locataire, FiltreStatistiquesVue filtre) {
        portee.appliquer(locataire);
        return parametres(jdbc.sql(StatistiquesCasSql.PAR_JOUR + filtre(filtre) + StatistiquesCasSql.GROUPER_JOUR), locataire, filtre)
                .query((ligne, rang) -> new CompteJourVue(ligne.getObject("debut", LocalDate.class), ligne.getLong("cas"))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteInstallationVue> parInstallation(LocataireId locataire, FiltreStatistiquesVue filtre) {
        portee.appliquer(locataire);
        return parametres(jdbc.sql(StatistiquesCasSql.PAR_INSTALLATION + filtre(filtre) + StatistiquesCasSql.GROUPER_INSTALLATION),
                locataire, filtre).query((ligne, rang) -> new CompteInstallationVue(ligne.getObject("installation_id", UUID.class),
                ligne.getLong("cas"))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasListeVue> casRetenus(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne) {
        portee.appliquer(locataire);
        return etats(StatistiquesCasSql.LISTE, StatistiquesCasSql.ORDONNER_LISTE, new Demande(locataire, filtre, etats)).param("borne", borne)
                .query((ligne, rang) -> new CasListeVue(ligne.getObject("id", UUID.class), ligne.getObject("patient_id", UUID.class),
                        Optional.ofNullable(ligne.getObject("installation_id", UUID.class)), ligne.getObject("debut", LocalDate.class),
                        Optional.ofNullable(ligne.getObject("etat_id", UUID.class)))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasResultatVue> resultatsDeclencheurs(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, int borne) {
        portee.appliquer(locataire);
        return etats(StatistiquesCasSql.RESULTATS, StatistiquesCasSql.ORDONNER_LISTE, new Demande(locataire, filtre, etats)).param("borne", borne)
                .query((ligne, rang) -> new CasResultatVue(ligne.getObject("id", UUID.class),
                        Optional.ofNullable(ligne.getObject("resultat_id", UUID.class)))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasListeVue> liste(LocataireId locataire, FiltreStatistiquesVue filtre, int borne) {
        portee.appliquer(locataire);
        return parametres(jdbc.sql(StatistiquesCasSql.LISTE + filtre(filtre) + StatistiquesCasSql.ORDONNER_LISTE), locataire, filtre)
                .param("borne", borne).query((ligne, rang) -> new CasListeVue(ligne.getObject("id", UUID.class),
                        ligne.getObject("patient_id", UUID.class), Optional.ofNullable(ligne.getObject("installation_id", UUID.class)),
                        ligne.getObject("debut", LocalDate.class), Optional.ofNullable(ligne.getObject("etat_id", UUID.class)))).list();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> catalogueProgrammes(LocataireId locataire) {
        return parametres.charger(locataire).programmes().map(catalogue -> catalogue.valeur().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> catalogueEtats(LocataireId locataire) {
        return parametres.charger(locataire).workflow().etats().map(CatalogueRef::valeur).map(UUID::toString);
    }

    private static String filtre(FiltreStatistiquesVue filtre) {
        return StatistiquesCasSql.FILTRE + (filtre.installations().isPresent() ? StatistiquesCasSql.INSTALLATIONS : "");
    }

    private static JdbcClient.StatementSpec parametres(JdbcClient.StatementSpec requete, LocataireId locataire,
                                                       FiltreStatistiquesVue filtre) {
        JdbcClient.StatementSpec complete = requete.param("locataire", locataire.valeur()).param("programme", filtre.programme())
                .param("debut", filtre.debut()).param("fin", filtre.fin());
        return filtre.installations().map(installations -> complete.param("installations", installations)).orElse(complete);
    }
}

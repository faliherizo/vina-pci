package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.ListeModulesMappeur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.LocataireLigneMappeur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.sql.LocataireSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Array;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class LocataireLectureAdaptateur implements LocataireLecture, EtatsLocatairesLecture {

    private final JdbcClient jdbc;
    private final PorteePlateforme portee;

    public LocataireLectureAdaptateur(JdbcClient jdbc, PorteePlateforme portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LocataireVue> lister(Pagination pagination, CriteresRegistre criteres) {
        portee.appliquer();
        Map<String, Object> filtre = Map.of("tousMotifs", criteres.recherche().isEmpty() ? 1 : 0,
                "motif", criteres.recherche().map(LocataireLectureAdaptateur::motif).orElse("%"),
                "tousStatuts", criteres.statut().isEmpty() ? 1 : 0, "statut", criteres.statut().map(Enum::name).orElse("ACTIF"));
        List<LocataireVue> elements = jdbc.sql(LocataireSql.LISTE).params(filtre)
                .param("limite", pagination.taille()).param("decalage", pagination.decalage())
                .query((ligne, rang) -> LocataireLigneMappeur.vue(ligne)).list();
        long total = jdbc.sql(LocataireSql.NOMBRE).params(filtre).query(Long.class).single();
        return new Page<>(elements, pagination.page(), pagination.taille(), total);
    }

    /** Modules inactifs lus par l'API JDBC standard ({@link Array}), joints dans la forme du mappeur ; colonne nulle : aucun. */
    static String inactifs(Array tableau) throws SQLException {
        return tableau == null ? "" : String.join(",", (String[]) tableau.getArray());
    }

    /** Motif {@code LIKE} du texte cherché : minuscules, caractères spéciaux pris littéralement (ST-65, CA-2). */
    static String motif(String recherche) {
        String litteral = recherche.toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + litteral + "%";
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EtatLocataireVue> etats(Pagination pagination) {
        portee.appliquer();
        List<EtatLocataireVue> elements = jdbc.sql(LocataireSql.ETATS).param("limite", pagination.taille())
                .param("decalage", pagination.decalage())
                .query((ligne, rang) -> new EtatLocataireVue(ligne.getObject("locataire_id", UUID.class), ligne.getString("code"),
                        ligne.getString("nom"), ligne.getString("motif_suspension") == null,
                        ListeModulesMappeur.codes(inactifs(ligne.getArray("modules_inactifs"))))).list();
        long total = jdbc.sql(LocataireSql.NOMBRE_TOUS).query(Long.class).single();
        return new Page<>(elements, pagination.page(), pagination.taille(), total);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocataireVue> parIdentifiant(LocataireId id) {
        portee.appliquer();
        return jdbc.sql(LocataireSql.PAR_IDENTIFIANT).param("id", id.valeur())
                .query((ligne, rang) -> LocataireLigneMappeur.vue(ligne)).optional();
    }
}

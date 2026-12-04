package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.ReadmissionMappeur;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.sql.ReadmissionsSql;
import org.springframework.data.domain.Limit;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Réadmissions sur PostgreSQL (ST-18) : requêtes paramétrées dans la portée du tenant (RLS) ; types d'admission programmés passés en clés
 * {@code systeme|code} (ST-33), types distincts lus en JPQL portable (ADR 0009, ADR 0039).
 */
@Repository
public class MesureReadmissionsAdaptateur implements MesureReadmissions {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;
    private final SejourDepot depot;

    public MesureReadmissionsAdaptateur(JdbcClient jdbc, PorteeLocataire portee, SejourDepot depot) {
        this.jdbc = jdbc;
        this.portee = portee;
        this.depot = depot;
    }

    @Override
    @Transactional(readOnly = true)
    public long sejoursIndex(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        return jdbc.sql(ReadmissionsSql.DENOMBREMENT_INDEX).params(parametres(locataire, criteres)).query(Long.class).single();
    }

    @Override
    @Transactional(readOnly = true)
    public long readmissions(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        return jdbc.sql(denombrement(criteres)).params(parametres(locataire, criteres)).query(Long.class).single();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReadmissionVue> detail(LocataireId locataire, CriteresReadmission criteres) {
        portee.appliquer(locataire);
        Map<String, Object> parametres = parametres(locataire, criteres);
        long total = jdbc.sql(denombrement(criteres)).params(parametres).query(Long.class).single();
        parametres.put("limite", criteres.pagination().taille());
        parametres.put("decalage", criteres.pagination().decalage());
        String detail = criteres.programmees().isEmpty() ? ReadmissionsSql.DETAIL : ReadmissionsSql.DETAIL_HORS_PROGRAMMEES;
        List<ReadmissionVue> lignes = jdbc.sql(detail).params(parametres)
                .query((ligne, rang) -> ReadmissionMappeur.readmission(ligne)).list();
        return new Page<>(lignes, criteres.pagination().page(), criteres.pagination().taille(), total);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeAdmissionVue> typesAdmission(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.typesAdmission(locataire.valeur(), Limit.of(ReferentielBorne.MAXIMUM));
    }

    private static String denombrement(CriteresReadmission criteres) {
        return criteres.programmees().isEmpty() ? ReadmissionsSql.DENOMBREMENT_READMISSIONS
                : ReadmissionsSql.DENOMBREMENT_READMISSIONS_HORS_PROGRAMMEES;
    }

    private static Map<String, Object> parametres(LocataireId locataire, CriteresReadmission criteres) {
        Map<String, Object> parametres = new HashMap<>();
        parametres.put("locataire", locataire.valeur());
        parametres.put("installation", criteres.installation());
        parametres.put("debut", criteres.debut().atStartOfDay());
        parametres.put("fin", criteres.fin().plusDays(1).atStartOfDay());
        parametres.put("delai", criteres.delaiJours());
        parametres.put("programmees", criteres.programmees().stream()
                .map(type -> type.systeme() + ReadmissionsSql.SEPARATEUR_TYPE + type.code()).toList());
        return parametres;
    }
}

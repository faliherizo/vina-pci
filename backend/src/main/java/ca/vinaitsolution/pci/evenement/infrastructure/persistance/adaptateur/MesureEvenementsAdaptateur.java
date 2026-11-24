package ca.vinaitsolution.pci.evenement.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.mappeur.RapportEvenementsMappeur;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.sql.RapportEvenementsSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rapport des événements sur PostgreSQL (ST-19) : requêtes paramétrées dans la portée du tenant (RLS). */
@Repository
public class MesureEvenementsAdaptateur implements MesureEvenements {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public MesureEvenementsAdaptateur(JdbcClient jdbc, PorteeLocataire portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteValeurVue> repartition(LocataireId locataire, CriteresRapportEvenements criteres) {
        portee.appliquer(locataire);
        Map<String, Object> parametres = parametres(locataire, criteres);
        parametres.put("maximum", VALEURS_MAXIMALES);
        return jdbc.sql(RapportEvenementsSql.REPARTITION).params(parametres).query((ligne, rang) -> RapportEvenementsMappeur.compte(ligne)).list();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EvenementRapporteVue> detail(LocataireId locataire, CriteresRapportEvenements criteres) {
        portee.appliquer(locataire);
        Map<String, Object> parametres = parametres(locataire, criteres);
        long total = jdbc.sql(RapportEvenementsSql.DENOMBREMENT).params(parametres).query(Long.class).single();
        parametres.put("limite", criteres.pagination().taille());
        parametres.put("decalage", criteres.pagination().decalage());
        List<EvenementRapporteVue> elements = jdbc.sql(RapportEvenementsSql.DETAIL).params(parametres)
                .query((ligne, rang) -> RapportEvenementsMappeur.evenement(ligne)).list();
        return new Page<>(elements, criteres.pagination().page(), criteres.pagination().taille(), total);
    }

    private static Map<String, Object> parametres(LocataireId locataire, CriteresRapportEvenements criteres) {
        Map<String, Object> parametres = new HashMap<>();
        parametres.put("locataire", locataire.valeur());
        parametres.put("formulaire", criteres.formulaire());
        parametres.put("installation", criteres.installation());
        parametres.put("champ", criteres.champ());
        parametres.put("debut", criteres.debut().atStartOfDay());
        parametres.put("fin", criteres.fin().plusDays(1).atStartOfDay());
        return parametres;
    }
}

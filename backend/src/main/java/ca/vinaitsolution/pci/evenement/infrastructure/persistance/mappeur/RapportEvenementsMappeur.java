package ca.vinaitsolution.pci.evenement.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/** Lignes du rapport des événements (ST-19) → vues ; une valeur absente du JSONB reste absente (champ non renseigné). */
public final class RapportEvenementsMappeur {

    private RapportEvenementsMappeur() {
    }

    public static CompteValeurVue compte(ResultSet ligne) throws SQLException {
        return new CompteValeurVue(Optional.ofNullable(ligne.getString("valeur")), ligne.getLong("nombre"));
    }

    public static EvenementRapporteVue evenement(ResultSet ligne) throws SQLException {
        return new EvenementRapporteVue(ligne.getObject("id", UUID.class), ligne.getObject("patient_id", UUID.class),
                ligne.getObject("installation_id", UUID.class), ligne.getTimestamp("moment").toLocalDateTime(), Optional.ofNullable(ligne.getString("valeur")));
    }
}

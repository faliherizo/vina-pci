package ca.vinaitsolution.pci.extraction.api.mappeur;

import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcEmisReponse;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcReponse;
import ca.vinaitsolution.pci.extraction.api.dto.ComptesOdbcReponse;
import ca.vinaitsolution.pci.extraction.api.dto.PointAccesOdbcReponse;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.application.vue.ComptesOdbcVue;

/** Vues des comptes ODBC → réponses de l'API (ST-74). */
public final class CompteOdbcMappeur {

    static final String SCHEMA = "rapports";

    private CompteOdbcMappeur() {
    }

    public static CompteOdbcEmisReponse emis(CompteOdbcEmisVue emis) {
        return new CompteOdbcEmisReponse(emis.valeur(), emis.motDePasse());
    }

    public static ComptesOdbcReponse comptes(ComptesOdbcVue vue) {
        return new ComptesOdbcReponse(vue.comptes().stream().map(CompteOdbcMappeur::compte).toList(),
                new PointAccesOdbcReponse(vue.pointAcces().hote(), vue.pointAcces().port(), vue.pointAcces().base(), SCHEMA), vue.plafond(),
                vue.modesOfferts().stream().sorted().map(Enum::name).toList());
    }

    private static CompteOdbcReponse compte(CompteOdbcVue compte) {
        return new CompteOdbcReponse(compte.nom(), compte.libelle(), compte.creePar(), compte.creeLe(), compte.renouveleLe().orElse(null),
                compte.mode().name());
    }
}

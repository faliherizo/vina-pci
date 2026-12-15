package ca.vinaitsolution.pci.extraction.infrastructure.proprietes;

import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Set;

/**
 * Point d'accès ODBC publié aux pilotes (ST-74) : hôte et port exposés aux postes, base de production ; modes de compte offerts par
 * l'installation (ST-77), MOT_DE_PASSE si rien n'est déclaré.
 */
@ConfigurationProperties("pci.extraction.odbc")
public record ProprietesOdbc(String hote, int port, String base, List<ModeCompteOdbc> modes) {

    public ProprietesOdbc {
        modes = modes == null || modes.isEmpty() ? List.of(ModeCompteOdbc.MOT_DE_PASSE) : List.copyOf(modes);
    }

    public ModesComptesOdbc modesOfferts() {
        return new ModesComptesOdbc(Set.copyOf(modes));
    }

    public PointAccesOdbcVue pointAcces() {
        return new PointAccesOdbcVue(hote, port, base);
    }
}

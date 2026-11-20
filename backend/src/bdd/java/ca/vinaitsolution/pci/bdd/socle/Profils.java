package ca.vinaitsolution.pci.bdd.socle;

import ca.vinaitsolution.pci.support.Jetons;
import io.cucumber.spring.ScenarioScope;

import java.util.ArrayList;
import java.util.List;

/**
 * Jetons des profils du jeu {@code profils.json} dans le tenant du scénario : chaque profil reçoit un rôle portant exactement ses
 * permissions (MT-07). « Sans jeton » : aucun en-tête ; « sans rôle » : utilisateur authentifié, sans permission.
 */
@ScenarioScope
public class Profils {

    public static final String SANS_JETON = "sans jeton";
    public static final String SANS_ROLE = "sans rôle";
    private static final JeuDeDonnees PROFILS = JeuDeDonnees.charger("profils");
    private final Monde monde;

    public Profils(Monde monde) {
        this.monde = monde;
    }

    public String jeton(String profil) {
        return switch (profil) {
            case SANS_JETON -> "";
            case SANS_ROLE -> Jetons.porteurSujet(monde.locataire(), "sans-role");
            default -> Jetons.porteur(monde.locataire(), permissions(profil));
        };
    }

    private static String[] permissions(String profil) {
        List<String> permissions = new ArrayList<>();
        PROFILS.noeud("/" + profil.replace("~", "~0").replace("/", "~1")).forEach(permission -> permissions.add(permission.asString()));
        return permissions.toArray(String[]::new);
    }
}

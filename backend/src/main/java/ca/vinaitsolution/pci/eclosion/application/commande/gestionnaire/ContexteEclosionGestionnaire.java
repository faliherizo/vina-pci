package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisiePerimetreVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Contrôles partagés des écritures (ST-06) : éclosion gérable dans la portée (404 sinon), lieux du tenant dans la portée
 * {@code eclosion.gerer} et mesures en vigueur du catalogue désigné (règles 4 et 5).
 */
public class ContexteEclosionGestionnaire {

    static final String LIEUX_REQUIS = "eclosion.lieux-requis";
    static final String LIEU_INCONNU = "eclosion.lieu-inconnu";
    static final String MESURE_INCONNUE = "eclosion.mesure-inconnue";

    private final EclosionRepository eclosions;
    private final ParametresEclosionRepository parametres;
    private final Voisins voisins;

    /** Ports des modules voisins et portée de l'utilisateur. */
    public record Voisins(RepertoireInstallations installations, ValeursEclosionGestionnaire valeurs, PorteeUtilisateur portee) {
    }

    public ContexteEclosionGestionnaire(EclosionRepository eclosions, ParametresEclosionRepository parametres, Voisins voisins) {
        this.eclosions = eclosions;
        this.parametres = parametres;
        this.voisins = voisins;
    }

    /** L'éclosion, si l'un de ses lieux est dans la portée de gestion ; sinon elle répond comme absente (CA-5). */
    public Eclosion gerable(LocataireId locataire, UUID eclosion) {
        return eclosions.charger(locataire, new EclosionId(eclosion))
                .filter(trouvee -> trouvee.perimetre().lieux().stream().anyMatch(this::estGerable))
                .orElseThrow(EclosionIntrouvable::new);
    }

    public ParametresEclosion parametres(LocataireId locataire) {
        return parametres.charger(locataire);
    }

    public boolean estEnVigueur(LocataireId locataire, Optional<CatalogueRef> catalogue, UUID valeur) {
        return voisins.valeurs().enVigueur(locataire, catalogue).contains(valeur);
    }

    public PorteeUtilisateur portee() {
        return voisins.portee();
    }

    public List<ErreurChamp> erreursPerimetre(LocataireId locataire, SaisiePerimetreVue saisie) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (saisie.lieux().isEmpty()) {
            erreurs.add(new ErreurChamp("lieux", LIEUX_REQUIS));
        } else if (!saisie.lieux().stream().allMatch(lieu -> estLieuGerable(locataire, lieu))) {
            erreurs.add(new ErreurChamp("lieux", LIEU_INCONNU));
        }
        Set<UUID> enVigueur = voisins.valeurs().enVigueur(locataire, parametres.charger(locataire).designation().mesures());
        if (!enVigueur.containsAll(saisie.mesures())) {
            erreurs.add(new ErreurChamp("mesures", MESURE_INCONNUE));
        }
        return erreurs;
    }

    public Eclosion.Perimetre perimetre(SaisiePerimetreVue saisie) {
        return new Eclosion.Perimetre(saisie.lieux().stream().map(InstallationRef::new).collect(Collectors.toUnmodifiableSet()),
                saisie.mesures().stream().map(ValeurRef::new).collect(Collectors.toUnmodifiableSet()));
    }

    private boolean estLieuGerable(LocataireId locataire, UUID lieu) {
        return estGerable(new InstallationRef(lieu)) && voisins.installations().installation(locataire, lieu.toString()).isPresent();
    }

    private boolean estGerable(InstallationRef lieu) {
        return voisins.portee().autorise(PermissionEclosion.GERER.code(), lieu.valeur().toString());
    }
}

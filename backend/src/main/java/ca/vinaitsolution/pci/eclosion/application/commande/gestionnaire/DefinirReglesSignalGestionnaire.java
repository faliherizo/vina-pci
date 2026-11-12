package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.DefinirReglesSignalCommande;
import ca.vinaitsolution.pci.eclosion.application.vue.RegleSignalVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Règles de signal du tenant (ST-06, règle 6) : programme en vigueur du catalogue désigné, seuil de 2 à 50, fenêtre de 1 à 14
 * jours, au plus 50 règles et une par programme. Les erreurs portent sur le champ {@code regles}, sans doublon.
 */
public class DefinirReglesSignalGestionnaire {

    static final String TROP_DE_REGLES = "eclosion.signal.trop-de-regles";
    static final String PROGRAMME_INCONNU = "eclosion.signal.programme-inconnu";
    static final String PROGRAMME_EN_DOUBLE = "eclosion.signal.programme-en-double";
    static final String SEUIL_INVALIDE = "eclosion.signal.seuil-invalide";
    static final String FENETRE_INVALIDE = "eclosion.signal.fenetre-invalide";

    private final ParametresEclosionRepository parametres;
    private final ValeursEclosionGestionnaire valeurs;

    public DefinirReglesSignalGestionnaire(ParametresEclosionRepository parametres, ValeursEclosionGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "eclosion.parametres.signaux")
    public void traiter(DefinirReglesSignalCommande commande) {
        LocataireId locataire = commande.locataire();
        ParametresEclosion courants = parametres.charger(locataire);
        Set<UUID> programmes = valeurs.enVigueur(locataire, courants.designation().programmes());
        Set<String> codes = new LinkedHashSet<>();
        if (commande.regles().size() > ReglesSignal.MAXIMUM) {
            codes.add(TROP_DE_REGLES);
        }
        commande.regles().forEach(regle -> codes.addAll(erreurs(regle, programmes)));
        if (commande.regles().stream().map(RegleSignalVue::programme).distinct().count() != commande.regles().size()) {
            codes.add(PROGRAMME_EN_DOUBLE);
        }
        if (!codes.isEmpty()) {
            throw new ValidationEchouee(codes.stream().map(code -> new ErreurChamp("regles", code)).toList());
        }
        courants.definir(new ReglesSignal(commande.regles().stream().map(regle -> new RegleSignal(
                new ValeurRef(regle.programme().orElseThrow()), regle.seuil().orElseThrow(), regle.fenetreJours().orElseThrow()))
                .toList()));
        parametres.enregistrer(courants);
    }

    private static List<String> erreurs(RegleSignalVue regle, Set<UUID> programmes) {
        return Stream.of(regle.programme().filter(programmes::contains).isEmpty() ? Optional.of(PROGRAMME_INCONNU) : Optional.<String>empty(),
                regle.seuil().filter(RegleSignal::estSeuilValide).isEmpty() ? Optional.of(SEUIL_INVALIDE) : Optional.<String>empty(),
                regle.fenetreJours().filter(RegleSignal::estFenetreValide).isEmpty() ? Optional.of(FENETRE_INVALIDE)
                        : Optional.<String>empty()).flatMap(Optional::stream).toList();
    }
}

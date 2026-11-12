package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.DefinirDenombrementsCommande;
import ca.vinaitsolution.pci.exposition.application.vue.DenombrementVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Modes de dénombrement du tenant (ST-03 bis, règle 3) : type en vigueur du catalogue désigné, mode connu du code, un mode par
 * type ; les erreurs portent sur le champ {@code denombrements}, sans doublon.
 */
public class DefinirDenombrementsGestionnaire {

    static final String TYPE_INCONNU = "exposition.denombrement.type-inconnu";
    static final String MODE_INCONNU = "exposition.denombrement.mode-inconnu";
    static final String TYPE_EN_DOUBLE = "exposition.denombrement.type-en-double";

    private final ParametresExpositionRepository parametres;
    private final ValeursExpositionGestionnaire valeurs;

    public DefinirDenombrementsGestionnaire(ParametresExpositionRepository parametres, ValeursExpositionGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "exposition.parametres.denombrer")
    public void traiter(DefinirDenombrementsCommande commande) {
        LocataireId locataire = commande.locataire();
        ParametresExposition courants = parametres.charger(locataire);
        Set<UUID> types = valeurs.enVigueur(locataire, courants.types());
        Set<String> codes = new LinkedHashSet<>();
        commande.denombrements().forEach(saisi -> {
            if (saisi.type().filter(types::contains).isEmpty()) {
                codes.add(TYPE_INCONNU);
            }
            if (saisi.mode().flatMap(ModeDenombrement::parNom).isEmpty()) {
                codes.add(MODE_INCONNU);
            }
        });
        if (commande.denombrements().stream().map(DenombrementVue::type).distinct().count() != commande.denombrements().size()) {
            codes.add(TYPE_EN_DOUBLE);
        }
        if (!codes.isEmpty()) {
            throw new ValidationEchouee(codes.stream().map(code -> new ErreurChamp("denombrements", code)).toList());
        }
        courants.definir(new Denombrements(commande.denombrements().stream().collect(Collectors.toMap(
                saisi -> new ValeurRef(saisi.type().orElseThrow()), saisi -> ModeDenombrement.parNom(saisi.mode().orElseThrow()).orElseThrow()))));
        parametres.enregistrer(courants);
    }
}

package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.mappeur.ValeurInterventionMappeur;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Ventilation par intervention publiée aux autres modules (ST-37, ADR 0046) : celle de la persistance, qui ne connaît que les codes, dont
 * chaque chirurgien reçoit le nom de sa valeur dans le catalogue du tenant. Le type de chirurgie n'est pas nommé.
 */
public class NommageChirurgiensGestionnaire implements VentilationInterventions {

    private final VentilationInterventions codes;
    private final ChirurgiensGestionnaire chirurgiens;

    public NommageChirurgiensGestionnaire(VentilationInterventions codes, ChirurgiensGestionnaire chirurgiens) {
        this.codes = codes;
        this.chirurgiens = chirurgiens;
    }

    @Override
    public Map<UUID, ValeurInterventionVue> attribuer(LocataireId locataire, AttributionInterventionsVue demande) {
        Map<UUID, ValeurInterventionVue> valeurs = codes.attribuer(locataire, demande);
        if (valeurs.isEmpty()) {
            return valeurs;
        }
        UnaryOperator<ValeurInterventionVue> nommer = nommeur(locataire, demande.axe());
        return valeurs.entrySet().stream().collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entree -> nommer.apply(entree.getValue())));
    }

    @Override
    public List<CompteInterventionsVue> interventions(LocataireId locataire, AxeInterventionVue axe, PeriodeInterventionsVue periode) {
        List<CompteInterventionsVue> comptes = codes.interventions(locataire, axe, periode);
        if (comptes.isEmpty()) {
            return comptes;
        }
        UnaryOperator<ValeurInterventionVue> nommer = nommeur(locataire, axe);
        return comptes.stream().map(compte -> new CompteInterventionsVue(nommer.apply(compte.valeur()), compte.interventions())).toList();
    }

    private UnaryOperator<ValeurInterventionVue> nommeur(LocataireId locataire, AxeInterventionVue axe) {
        if (!AxeInterventionVue.CHIRURGIEN.equals(axe)) {
            return UnaryOperator.identity();
        }
        Function<String, Optional<String>> noms = chirurgiens.noms(locataire);
        return valeur -> ValeurInterventionMappeur.valeur(valeur.code(), noms.apply(valeur.code()));
    }
}

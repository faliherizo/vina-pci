package ca.vinaitsolution.pci.analytique.application.mappeur;

import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;

import java.util.Optional;
import java.util.UUID;

/** Indicateur → vue (définition, formule, version). */
public final class IndicateurVueMappeur {

    private IndicateurVueMappeur() {
    }

    public static IndicateurVue vue(Indicateur indicateur) {
        Formule formule = indicateur.formule();
        Optional<UUID> type = formule.denominateur() instanceof Denominateur.Exposition exposition
                ? Optional.of(exposition.type().valeur()) : Optional.empty();
        return new IndicateurVue(indicateur.id().valeur(), indicateur.identite().code().valeur(), indicateur.libelles(),
                new IndicateurVue.FormuleVue(formule.programme().valeur(), formule.etats().stream().map(ValeurRef::valeur).sorted().toList(),
                        formule.denominateur().nom(), type, formule.multiplicateur()), indicateur.suivi().version());
    }
}

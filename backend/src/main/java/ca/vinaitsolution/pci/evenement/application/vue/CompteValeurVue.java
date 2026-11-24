package ca.vinaitsolution.pci.evenement.application.vue;

import java.util.Optional;

/** Nombre d'événements pour une valeur du champ de répartition (ST-19) ; valeur absente : champ non renseigné. */
public record CompteValeurVue(Optional<String> valeur, long nombre) {
}

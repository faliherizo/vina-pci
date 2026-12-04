package ca.vinaitsolution.pci.notification.application.vue;

import java.time.Instant;
import java.util.UUID;

/** Avis lu par un utilisateur : type, vue vers laquelle il mène, moment, et s'il l'a déjà lu (ST-32). */
public record AvisVue(UUID id, String type, String chemin, Instant emisLe, boolean estLu) {
}

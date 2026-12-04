package ca.vinaitsolution.pci.mortalite.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;

/**
 * Port publié aux autres modules (ST-34, ADR 0044) : un message ADT signale peut-être un décès. Le module décide s'il en est un (PID-30,
 * PID-29, ou PV1-36 traduit par la correspondance du tenant), le crée ou le met à jour selon la priorité entre ADT et saisie. Vrai si
 * un décès a été créé ou modifié ; jamais d'erreur métier : un signal insuffisant est simplement sans effet.
 */
public interface EnregistrementDeces {

    boolean signaler(LocataireId locataire, DecesSignaleVue signale);
}

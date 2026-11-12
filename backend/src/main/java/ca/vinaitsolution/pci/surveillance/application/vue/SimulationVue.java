package ca.vinaitsolution.pci.surveillance.application.vue;

/** Issue d'une simulation (CA-3) : résultats évalués, candidats qui auraient été créés ; tronquée si la borne est atteinte. */
public record SimulationVue(int resultatsEvalues, int candidats, boolean estTronquee) {
}

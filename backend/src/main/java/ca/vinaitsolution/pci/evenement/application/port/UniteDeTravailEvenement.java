package ca.vinaitsolution.pci.evenement.application.port;

import java.util.function.Supplier;

/** Exécute la saisie et le signalement de façon atomique (ST-23, H-4) : ni événement sans alerte, ni alerte sans événement. */
public interface UniteDeTravailEvenement {

    <T> T executer(Supplier<T> traitement);
}

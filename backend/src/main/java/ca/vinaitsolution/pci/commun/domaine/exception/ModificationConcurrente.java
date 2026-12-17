package ca.vinaitsolution.pci.commun.domaine.exception;

/**
 * Une autre écriture a modifié la même donnée entre sa lecture et son enregistrement, et le geste n'a pas pu être rejoué sur l'état
 * à jour (ADR 0069) : l'utilisateur recharge et refait son geste.
 */
public class ModificationConcurrente extends ConflitMetier {

    public static final String CODE = "commun.concurrence.modification-concurrente";

    public ModificationConcurrente() {
        super(CODE);
    }
}

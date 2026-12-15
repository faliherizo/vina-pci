package ca.vinaitsolution.pci.commun.infrastructure.sgbd;

/**
 * Transaction en lecture seule qui voit toute la base telle qu'à son premier accès, quelles que soient les écritures concurrentes, et
 * sans les bloquer (export de portabilité, ADR 0016). Le niveau d'isolation qui le garantit dépend du moteur : une implémentation par
 * dialecte (ADR 0039), choisie par {@code pci.sgbd.moteur}.
 */
public interface InstantaneLecture {

    void executer(Runnable travail);
}

package ca.vinaitsolution.pci.patient.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** La valeur d'un identifiant unique appartient déjà à un autre patient du tenant (sans dire lequel). */
public class IdentifiantDejaAttribue extends ConflitMetier {

    public static final String CODE = "patient.identifiant.deja-attribue";

    public IdentifiantDejaAttribue() {
        super(CODE);
    }
}

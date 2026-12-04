package ca.vinaitsolution.pci.organisation.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Unité inconnue de cette installation du tenant, ou hors de la portée de l'utilisateur (ST-36 b). */
public class UniteIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "organisation.unite.introuvable";

    public UniteIntrouvable() {
        super(CODE);
    }
}

package ca.vinaitsolution.pci.identiteoidc.domaine.valeur;

/** Issue du contrôle d'une réponse à un défi anti-robot. */
public enum Verdict {
    /** Réponse juste, défi en cours de validité et jamais utilisé. */
    ACCEPTE,
    /** Aucune réponse : le navigateur n'a pas résolu le défi (JavaScript désactivé, soumission forgée). */
    REPONSE_ABSENTE,
    /** Aucun défi en attente : jamais émis, ou déjà consommé (usage unique). */
    DEFI_INCONNU,
    /** Le défi est échu. */
    DEFI_ECHU,
    /** Le nombre soumis n'est pas la solution du défi. */
    REPONSE_FAUSSE;

    public boolean estAccepte() {
        return this == ACCEPTE;
    }
}

package ca.vinaitsolution.pci.commun.infrastructure.journal;

/** Catégories ECS (`event.category`) des faits acheminés vers le SIEM (ST-40) ; valeurs imposées par le schéma ECS 8. */
public enum CategorieSiem {
    AUTHENTIFICATION("authentication"),
    ACCES("iam"),
    DONNEES("database"),
    INTRUSION("intrusion_detection"),
    PROCESSUS("process");

    private final String ecs;

    CategorieSiem(String ecs) {
        this.ecs = ecs;
    }

    public String ecs() {
        return ecs;
    }
}

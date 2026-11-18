package ca.vinaitsolution.pci.locataire.domaine.entite;

import ca.vinaitsolution.pci.locataire.domaine.exception.OffreEnUsage;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.DefinitionOffre;
import ca.vinaitsolution.pci.locataire.domaine.valeur.OffreId;

import java.util.Objects;

/**
 * Offre du catalogue de la plateforme (MT-10 b). Invariant : la composition d'une offre attribuée ne change plus ; son nom, son
 * quota et son plafond restent modifiables, avec effet immédiat pour les tenants qui l'ont.
 */
public final class Offre {

    private final OffreId id;
    private final CodeOffre code;
    private DefinitionOffre definition;

    public Offre(OffreId id, CodeOffre code, DefinitionOffre definition) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.definition = Objects.requireNonNull(definition, "definition");
    }

    public void modifier(DefinitionOffre nouvelle, boolean estAttribuee) {
        if (estAttribuee && !nouvelle.composition().equals(definition.composition())) {
            throw new OffreEnUsage();
        }
        definition = nouvelle;
    }

    public OffreId id() {
        return id;
    }

    public CodeOffre code() {
        return code;
    }

    public DefinitionOffre definition() {
        return definition;
    }
}

package ca.vinaitsolution.pci.surveillance.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;

import java.util.List;
import java.util.Optional;

public interface DefinitionRepository {

    /** @throws ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise si le code est pris */
    void ajouter(Definition definition);

    void mettreAJour(Definition definition);

    Optional<Definition> charger(LocataireId locataire, DefinitionId id);

    /** Définitions du tenant ayant au moins une version publiée (référentiel borné, ≤ 200). */
    List<Definition> publiees(LocataireId locataire);
}

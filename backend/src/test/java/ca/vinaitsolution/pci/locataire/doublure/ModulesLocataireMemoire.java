package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ModulesLocataireLecture;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Doublure des modules désactivés : un tenant n'existe qu'une fois inscrit (comme une ligne du registre), tous modules actifs. */
public class ModulesLocataireMemoire implements ModulesLocataireRepository, ModulesLocataireLecture {

    private final Map<LocataireId, Set<CodeModule>> registre = new HashMap<>();

    public void inscrire(LocataireId locataire) {
        registre.put(locataire, Set.of());
    }

    @Override
    public Optional<ModulesLocataire> charger(LocataireId locataire) {
        return Optional.ofNullable(registre.get(locataire)).map(inactifs -> new ModulesLocataire(locataire, inactifs));
    }

    @Override
    public void enregistrer(ModulesLocataire modules) {
        registre.computeIfPresent(modules.locataire(), (locataire, avant) -> modules.inactifs());
    }

    @Override
    public Optional<Set<String>> inactifs(LocataireId locataire) {
        return Optional.ofNullable(registre.get(locataire)).map(codes -> codes.stream().map(CodeModule::valeur).collect(Collectors.toSet()));
    }
}

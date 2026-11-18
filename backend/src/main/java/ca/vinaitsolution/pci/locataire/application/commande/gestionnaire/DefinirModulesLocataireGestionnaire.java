package ca.vinaitsolution.pci.locataire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.locataire.application.commande.DefinirModulesLocataireCommande;
import ca.vinaitsolution.pci.locataire.application.port.ModulesConnus;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.exception.LocataireIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Désactive les modules désignés d'un tenant et réactive tous les autres (MT-10 a) : la demande est validée avant tout accès au
 * registre ; l'effet vaut dès la requête suivante de ses utilisateurs (permissions retirées à la résolution, ADR 0019).
 */
public class DefinirModulesLocataireGestionnaire {

    private final ModulesConnus connus;
    private final ModulesLocataireRepository modules;

    public DefinirModulesLocataireGestionnaire(ModulesConnus connus, ModulesLocataireRepository modules) {
        this.connus = connus;
        this.modules = modules;
    }

    public void traiter(DefinirModulesLocataireCommande commande) {
        Set<CodeModule> inactifs = commande.inactifs().stream().map(String::strip).map(CodeModule::new).collect(Collectors.toSet());
        connus.politique().verifier(inactifs);
        modules.charger(commande.locataire()).orElseThrow(LocataireIntrouvable::new);
        modules.enregistrer(new ModulesLocataire(commande.locataire(), inactifs));
    }
}

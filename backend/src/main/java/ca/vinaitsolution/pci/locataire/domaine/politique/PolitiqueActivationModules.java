package ca.vinaitsolution.pci.locataire.domaine.politique;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;

import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Règles d'activation (MT-10 a, règle 2) : on ne désactive qu'un module connu, jamais un module du socle, et jamais un module
 * dont dépend un module qui reste actif. Socle et dépendances sont des données de configuration.
 */
public record PolitiqueActivationModules(Set<CodeModule> connus, Set<CodeModule> socle, Map<CodeModule, Set<CodeModule>> dependances) {

    static final String CHAMP = "inactifs";
    static final String INCONNU = "locataire.module-inconnu";
    static final String SOCLE = "locataire.module-socle";
    static final String DEPENDANCE = "locataire.module-dependance";

    public PolitiqueActivationModules {
        connus = Set.copyOf(connus);
        socle = Set.copyOf(socle);
        dependances = Map.copyOf(dependances);
    }

    public boolean estSocle(CodeModule module) {
        return socle.contains(module);
    }

    public Set<CodeModule> dependancesDe(CodeModule module) {
        return dependances.getOrDefault(module, Set.of());
    }

    /** Refuse, toutes erreurs rapportées en une fois sur le champ {@code inactifs}, une désactivation contraire aux règles. */
    public void verifier(Set<CodeModule> inactifs) {
        Stream<String> inconnus = inactifs.stream().filter(module -> !connus.contains(module)).map(module -> INCONNU);
        Stream<String> duSocle = inactifs.stream().filter(socle::contains).map(module -> SOCLE);
        Stream<String> requis = connus.stream().filter(module -> !inactifs.contains(module))
                .filter(actif -> dependancesDe(actif).stream().anyMatch(inactifs::contains)).map(module -> DEPENDANCE);
        var erreurs = Stream.of(inconnus, duSocle, requis).flatMap(codes -> codes).distinct()
                .map(code -> new ErreurChamp(CHAMP, code)).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
    }
}

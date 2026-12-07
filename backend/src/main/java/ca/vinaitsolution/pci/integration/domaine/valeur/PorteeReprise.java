package ca.vinaitsolution.pci.integration.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Portée d'une reprise du système maison choisie par le pilote (ST-52, réponse D-99) : date à partir de laquelle les données sont
 * reprises et, pour les portages, codes d'agent retenus tels qu'ils figurent dans le fichier (aucun = tous). Sans date saisie, la
 * profondeur est de {@link #PROFONDEUR_PAR_DEFAUT} avant le jour (hypothèse Q-105, comportement de ST-47 à ST-50).
 */
public record PorteeReprise(LocalDate depuis, Set<String> agents) {

    public static final Period PROFONDEUR_PAR_DEFAUT = Period.ofYears(2);
    public static final int AGENTS_MAXIMUM = 50;
    public static final int LONGUEUR_AGENT = 100;
    static final String DEPUIS_FUTURE = "integration.reprise.depuis-future";
    static final String AGENTS_INVALIDES = "integration.reprise.agents-invalides";

    public PorteeReprise {
        Objects.requireNonNull(depuis, "depuis");
        agents = Set.copyOf(agents);
    }

    /**
     * Portée saisie, validée : date au plus égale au jour ; au plus 50 codes non vides d'au plus 100 caractères, sans caractère de
     * contrôle.
     */
    public static PorteeReprise de(Optional<LocalDate> depuis, List<String> agents, LocalDate aujourdhui) {
        LocalDate limite = depuis.orElse(aujourdhui.minus(PROFONDEUR_PAR_DEFAUT));
        if (limite.isAfter(aujourdhui)) {
            throw ValidationEchouee.surLeChamp("depuis", DEPUIS_FUTURE);
        }
        if (agents.size() > AGENTS_MAXIMUM || agents.stream().anyMatch(PorteeReprise::estCodeInvalide)) {
            throw ValidationEchouee.surLeChamp("agents", AGENTS_INVALIDES);
        }
        Set<String> normalises = new TreeSet<>();
        agents.forEach(code -> normalises.add(normaliser(code)));
        return new PorteeReprise(limite, normalises);
    }

    /** Vrai pour une date antérieure à la portée : la donnée levée, clôturée ou débutée ce jour-là n'est pas reprise. */
    public boolean estAvant(LocalDate jour) {
        return jour.isBefore(depuis);
    }

    /** Vrai si l'agent est retenu : aucun filtre, ou code listé (sans égard à la casse ni aux blancs). */
    public boolean retient(String agent) {
        return agents.isEmpty() || agents.contains(normaliser(agent));
    }

    /** Codes retenus, triés, pour le rapport. */
    public List<String> agentsTries() {
        return List.copyOf(new TreeSet<>(agents));
    }

    /** Code vide, trop long ou portant un caractère de contrôle (saut de ligne, tabulation). */
    private static boolean estCodeInvalide(String code) {
        return code == null || code.isBlank() || code.strip().length() > LONGUEUR_AGENT
                || code.strip().chars().anyMatch(Character::isISOControl);
    }

    private static String normaliser(String code) {
        return code.strip().toUpperCase(Locale.ROOT);
    }
}

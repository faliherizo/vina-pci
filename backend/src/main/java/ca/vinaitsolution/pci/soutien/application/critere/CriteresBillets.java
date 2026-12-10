package ca.vinaitsolution.pci.soutien.application.critere;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;

import java.util.Arrays;
import java.util.Optional;

/** Filtres de la file des billets de la console (ST-68, CA-4). */
public record CriteresBillets(Optional<Priorite> priorite, Optional<StatutBillet> statut, boolean ouvertsSeulement) {

    public static final CriteresBillets AUCUN = new CriteresBillets(Optional.empty(), Optional.empty(), false);
    static final String PRIORITE_INVALIDE = "soutien.priorite-invalide";
    static final String STATUT_INVALIDE = "soutien.statut-invalide";

    /** Filtres reçus en texte ; vide ou absent = sans filtre, valeur inconnue refusée sur son champ. */
    public static CriteresBillets depuis(Optional<String> priorite, Optional<String> statut, boolean ouvertsSeulement) {
        return new CriteresBillets(priorite.filter(valeur -> !valeur.isBlank()).map(CriteresBillets::priorite),
                statut.filter(valeur -> !valeur.isBlank()).map(CriteresBillets::statut), ouvertsSeulement);
    }

    private static Priorite priorite(String valeur) {
        return Arrays.stream(Priorite.values()).filter(priorite -> priorite.name().equals(valeur)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("priorite", PRIORITE_INVALIDE));
    }

    private static StatutBillet statut(String valeur) {
        return Arrays.stream(StatutBillet.values()).filter(statut -> statut.name().equals(valeur)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("statut", STATUT_INVALIDE));
    }
}

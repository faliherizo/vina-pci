package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.List;

/** Critères d'une version : 1 à 10, tous requis (ET), ST-03 règle 6. */
public record Criteres(List<Critere> liste) {

    public static final int MAXIMUM = 10;
    static final String NOMBRE_INVALIDE = "surveillance.criteres.nombre-invalide";

    public Criteres {
        liste = List.copyOf(liste);
        if (liste.isEmpty() || liste.size() > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("criteres", NOMBRE_INVALIDE);
        }
    }

    public boolean sontSatisfaits(FaitsResultat faits) {
        return liste.stream().allMatch(critere -> critere.estSatisfait(faits));
    }

    /** Types des critères satisfaits, dans l'ordre de la définition (justification tracée, règle 3). */
    public List<TypeCritere> satisfaits(FaitsResultat faits) {
        return liste.stream().filter(critere -> critere.estSatisfait(faits)).map(Critere::type).toList();
    }
}

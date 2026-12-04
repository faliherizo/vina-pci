package ca.vinaitsolution.pci.locataire.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Période d'un arrêt planifié (ST-41, règle 2) : début et fin obligatoires, la fin strictement après le début. */
public record PeriodeArret(Instant debut, Instant fin) {

    static final String DATE_OBLIGATOIRE = "locataire.arret.date-obligatoire";
    static final String FIN_AVANT_DEBUT = "locataire.arret.fin-avant-debut";

    public PeriodeArret {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (debut == null) {
            erreurs.add(new ErreurChamp("debut", DATE_OBLIGATOIRE));
        }
        if (fin == null) {
            erreurs.add(new ErreurChamp("fin", DATE_OBLIGATOIRE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        if (!fin.isAfter(debut)) {
            throw ValidationEchouee.surLeChamp("fin", FIN_AVANT_DEBUT);
        }
    }
}

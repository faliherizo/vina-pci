package ca.vinaitsolution.pci.parcours.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Le rendez-vous transmis est déjà connu pour un autre patient (ST-51) : jamais de rattachement silencieux. */
public class RendezVousAutrePatient extends RegleMetierViolee {

    public static final String CODE = "parcours.rendez-vous.autre-patient";

    public RendezVousAutrePatient() {
        super(CODE);
    }
}

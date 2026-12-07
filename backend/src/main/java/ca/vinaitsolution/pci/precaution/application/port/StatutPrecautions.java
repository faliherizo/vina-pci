package ca.vinaitsolution.pci.precaution.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;

/**
 * Port publié aux autres modules (ST-51) : le patient est-il sous une précaution additionnelle active ce jour, dans une installation
 * quelconque du tenant ? Active ce jour : débutée au plus tard ce jour, non levée ou levée ce jour ou après (comme le statut de
 * porteur de ST-22 : levée incluse).
 */
public interface StatutPrecautions {

    /** {@code patient} : identifiant du patient (UUID textuel). */
    boolean estSousPrecautionsLe(LocataireId locataire, String patient, LocalDate jour);
}

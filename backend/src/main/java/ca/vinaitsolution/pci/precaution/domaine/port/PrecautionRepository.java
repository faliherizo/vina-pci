package ca.vinaitsolution.pci.precaution.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PrecautionRepository {

    void ajouter(Precaution precaution);

    void mettreAJour(Precaution precaution);

    /** Conserve l'origine d'une précaution reprise (ST-54) ; une précaution absente du tenant est introuvable. */
    void annoter(LocataireId locataire, PrecautionId precaution, OriginePrecaution origine);

    Optional<Precaution> charger(LocataireId locataire, PrecautionId id);

    /** Une précaution de ce patient, de ce type et de ce début existe-t-elle déjà dans le tenant (doublon d'une reprise, ST-48) ? */
    boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut);
}

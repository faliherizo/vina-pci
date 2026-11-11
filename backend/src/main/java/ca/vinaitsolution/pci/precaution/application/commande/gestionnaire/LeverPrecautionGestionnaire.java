package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.precaution.application.commande.LeverPrecautionCommande;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Lève une précaution du patient (ST-04, CA-2, CA-6) : fin et motif de levée en vigueur exigés ; une précaution d'un autre
 * patient, d'un autre tenant ou hors de la portée de gestion est introuvable (404).
 */
public class LeverPrecautionGestionnaire {

    static final String FIN_REQUISE = "precaution.fin-requise";

    private final PrecautionRepository precautions;
    private final ValeursPrecautionGestionnaire valeurs;
    private final ContextePrecautionGestionnaire contexte;

    public LeverPrecautionGestionnaire(PrecautionRepository precautions, ValeursPrecautionGestionnaire valeurs,
                                       ContextePrecautionGestionnaire contexte) {
        this.precautions = precautions;
        this.valeurs = valeurs;
        this.contexte = contexte;
    }

    public void traiter(LeverPrecautionCommande commande) {
        Precaution precaution = precautions.charger(commande.locataire(), new PrecautionId(commande.precaution()))
                .filter(trouvee -> trouvee.declaration().patient().valeur().equals(commande.patient()))
                .filter(trouvee -> contexte.estVisible(trouvee.declaration().installation().valeur(), PermissionPrecaution.GERER))
                .orElseThrow(PrecautionIntrouvable::new);
        LeverPrecautionCommande.Saisie saisie = commande.saisie();
        List<ErreurChamp> erreurs = Stream.of(
                saisie.fin().isEmpty() ? Optional.of(new ErreurChamp("fin", FIN_REQUISE)) : Optional.<ErreurChamp>empty(),
                valeurs.erreur(commande.locataire(), RolePrecaution.MOTIF_LEVEE, saisie.motifLevee()))
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        precaution.lever(new Levee(saisie.fin().orElseThrow(), new ValeurRef(saisie.motifLevee().orElseThrow())));
        precautions.mettreAJour(precaution);
    }
}

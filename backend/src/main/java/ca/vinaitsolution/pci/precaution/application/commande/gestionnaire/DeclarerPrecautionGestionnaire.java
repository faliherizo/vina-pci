package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.DeclarerPrecautionCommande;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Déclare une précaution (ST-04, règles 2 et 6) ; toutes les erreurs de champ sont rendues ensemble. */
public class DeclarerPrecautionGestionnaire {

    static final String DEBUT_REQUIS = "precaution.debut-requis";

    private final PrecautionRepository precautions;
    private final ValeursPrecautionGestionnaire valeurs;
    private final ContextePrecautionGestionnaire contexte;
    private final GenerateurIdentifiant generateur;

    public DeclarerPrecautionGestionnaire(PrecautionRepository precautions, ValeursPrecautionGestionnaire valeurs,
                                          ContextePrecautionGestionnaire contexte, GenerateurIdentifiant generateur) {
        this.precautions = precautions;
        this.valeurs = valeurs;
        this.contexte = contexte;
        this.generateur = generateur;
    }

    public PrecautionId traiter(DeclarerPrecautionCommande commande) {
        LocataireId locataire = commande.locataire();
        DeclarerPrecautionCommande.Saisie saisie = commande.saisie();
        contexte.exigerPatient(locataire, commande.patient());
        List<ErreurChamp> erreurs = Stream.of(contexte.erreurInstallation(locataire, saisie.installation()),
                valeurs.erreur(locataire, RolePrecaution.TYPE, saisie.type()),
                valeurs.erreur(locataire, RolePrecaution.MOTIF, saisie.motif()),
                saisie.debut().isEmpty() ? Optional.of(new ErreurChamp("debut", DEBUT_REQUIS)) : Optional.<ErreurChamp>empty())
                .flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        Precaution precaution = Precaution.declarer(new PrecautionId(generateur.nouveau()), locataire, new Declaration(
                new PatientRef(commande.patient()), new InstallationRef(saisie.installation().orElseThrow()),
                new Declaration.Motivation(new ValeurRef(saisie.type().orElseThrow()), new ValeurRef(saisie.motif().orElseThrow())),
                saisie.debut().orElseThrow()));
        precautions.ajouter(precaution);
        return precaution.id();
    }
}

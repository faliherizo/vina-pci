package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Formule d'un indicateur (règle 5) : programme et états en vigueur des catalogues de la surveillance, dénominateur connu du code
 * (type d'exposition en vigueur s'il est choisi), multiplicateur de 1 à 100 000 ; toutes les erreurs de champ ensemble.
 */
public class FabriqueFormuleGestionnaire {

    static final String PROGRAMME_INCONNU = "analytique.formule.programme-inconnu";
    static final String ETAT_INCONNU = "analytique.formule.etat-inconnu";
    static final String DENOMINATEUR_INCONNU = "analytique.formule.denominateur-inconnu";
    static final String TYPE_INCONNU = "analytique.formule.type-inconnu";
    static final String MULTIPLICATEUR_INVALIDE = "analytique.formule.multiplicateur-invalide";
    static final String PATIENTS_JOURS = "PATIENTS_JOURS";
    static final String EXPOSITION = "EXPOSITION";

    private final ValeursAnalytiqueGestionnaire valeurs;

    public FabriqueFormuleGestionnaire(ValeursAnalytiqueGestionnaire valeurs) {
        this.valeurs = valeurs;
    }

    public List<ErreurChamp> erreurs(LocataireId locataire, SaisieFormuleVue saisie) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (saisie.programme().filter(ValeursAnalytiqueGestionnaire.enVigueur(valeurs.programmes(locataire))::contains).isEmpty()) {
            erreurs.add(new ErreurChamp("programmeId", PROGRAMME_INCONNU));
        }
        if (!ValeursAnalytiqueGestionnaire.enVigueur(valeurs.etats(locataire)).containsAll(saisie.etats())) {
            erreurs.add(new ErreurChamp("etats", ETAT_INCONNU));
        }
        erreurs.addAll(erreursDenominateur(locataire, saisie));
        if (saisie.multiplicateur().filter(Formule::estMultiplicateurValide).isEmpty()) {
            erreurs.add(new ErreurChamp("multiplicateur", MULTIPLICATEUR_INVALIDE));
        }
        return erreurs;
    }

    /** Formule d'une saisie déjà contrôlée par {@link #erreurs}. */
    public static Formule formule(SaisieFormuleVue saisie) {
        Denominateur denominateur = EXPOSITION.equals(saisie.denominateur().orElseThrow())
                ? new Denominateur.Exposition(new ValeurRef(saisie.typeExposition().orElseThrow())) : new Denominateur.PatientsJours();
        return new Formule(new ValeurRef(saisie.programme().orElseThrow()),
                saisie.etats().stream().map(ValeurRef::new).collect(Collectors.toSet()), denominateur, saisie.multiplicateur().orElseThrow());
    }

    private List<ErreurChamp> erreursDenominateur(LocataireId locataire, SaisieFormuleVue saisie) {
        Optional<String> denominateur = saisie.denominateur().filter(nom -> PATIENTS_JOURS.equals(nom) || EXPOSITION.equals(nom));
        if (denominateur.isEmpty()) {
            return List.of(new ErreurChamp("denominateur", DENOMINATEUR_INCONNU));
        }
        boolean estTypeRequis = EXPOSITION.equals(denominateur.get());
        boolean estTypeConnu = saisie.typeExposition().filter(ValeursAnalytiqueGestionnaire.enVigueur(valeurs.typesExposition(locataire))
                ::contains).isPresent();
        return estTypeRequis && !estTypeConnu ? List.of(new ErreurChamp("typeExpositionId", TYPE_INCONNU)) : List.of();
    }
}

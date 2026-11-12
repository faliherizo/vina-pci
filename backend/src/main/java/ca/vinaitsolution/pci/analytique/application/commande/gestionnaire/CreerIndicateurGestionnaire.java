package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateursTropNombreux;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;

import java.util.ArrayList;
import java.util.List;

/** Crée un indicateur du tenant (ST-08, règle 5) : code libre et unique (409), libellé français, formule contrôlée (400). */
public class CreerIndicateurGestionnaire {

    static final String CODE_INVALIDE = "analytique.indicateur.code-invalide";
    static final String LIBELLE_REQUIS = "analytique.indicateur.libelle-requis";
    static final String FRANCAIS = "fr-CA";

    private final IndicateurRepository indicateurs;
    private final FabriqueFormuleGestionnaire fabrique;
    private final Services services;

    /** Services techniques injectés : identifiants et horloge. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public CreerIndicateurGestionnaire(IndicateurRepository indicateurs, FabriqueFormuleGestionnaire fabrique, Services services) {
        this.indicateurs = indicateurs;
        this.fabrique = fabrique;
        this.services = services;
    }

    @ModificationConfiguration(domaine = "analytique.indicateur.creer")
    public IndicateurId traiter(CreerIndicateurCommande commande) {
        LocataireId locataire = commande.locataire();
        SaisieIndicateurVue saisie = commande.saisie();
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (saisie.code().filter(CodeIndicateur::estValide).isEmpty()) {
            erreurs.add(new ErreurChamp("code", CODE_INVALIDE));
        }
        if (saisie.libelles().getOrDefault(FRANCAIS, "").isBlank()) {
            erreurs.add(new ErreurChamp("libelles", LIBELLE_REQUIS));
        }
        erreurs.addAll(fabrique.erreurs(locataire, saisie.formule()));
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        CodeIndicateur code = new CodeIndicateur(saisie.code().orElseThrow());
        if (indicateurs.codeUtilise(locataire, code)) {
            throw new CodeDejaUtilise();
        }
        if (indicateurs.lister(locataire).size() >= IndicateurRepository.MAXIMUM) {
            throw new IndicateursTropNombreux();
        }
        Indicateur indicateur = Indicateur.creer(new Indicateur.Identite(new IndicateurId(services.generateur().nouveau()), locataire, code),
                saisie.libelles(), FabriqueFormuleGestionnaire.formule(saisie.formule()),
                new Signature(commande.auteur(), services.horloge().maintenant()));
        indicateurs.ajouter(indicateur);
        return indicateur.id();
    }
}

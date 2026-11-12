package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.surveillance.application.commande.CorrigerCasCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;

import java.util.Optional;

/** Corrige un cas déclaré sans décision (ST-02, règle 8, CA-6), dans la portée de déclaration. */
public class CorrigerCasGestionnaire {

    private final ContexteCasGestionnaire contexte;
    private final ControleSaisieCasGestionnaire controle;

    public CorrigerCasGestionnaire(ContexteCasGestionnaire contexte, ControleSaisieCasGestionnaire controle) {
        this.contexte = contexte;
        this.controle = controle;
    }

    public void traiter(CorrigerCasCommande commande) {
        Cas cas = contexte.chargerVisible(commande.locataire(), commande.cas(), PermissionSurveillance.DECLARER);
        ConstatCas correction = controle.constat(commande.locataire(), commande.saisie());
        cas.corriger(correction, commande.version());
        contexte.depot().mettreAJour(cas, Optional.empty());
    }
}

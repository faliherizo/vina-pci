package ca.vinaitsolution.pci.locataire.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.locataire.api.dto.LocataireReponse;
import ca.vinaitsolution.pci.locataire.api.dto.NouveauLocataireDemande;
import ca.vinaitsolution.pci.locataire.application.commande.InscrireLocataireCommande;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;

import java.util.Arrays;
import java.util.Optional;

/** Demandes ⇄ commandes et vues → réponses de la console plateforme. */
public final class LocataireMappeur {

    public static final String ACTIF = "ACTIF";
    public static final String SUSPENDU = "SUSPENDU";
    static final String STATUT_INCONNU = "locataire.statut-inconnu";

    private LocataireMappeur() {
    }

    public static InscrireLocataireCommande commande(NouveauLocataireDemande demande) {
        return new InscrireLocataireCommande(demande.code(), demande.nom(), demande.languesActives(), demande.fuseauHoraire(),
                demande.administrateurInitial());
    }

    /** Filtres du registre (ST-65, CA-2) : statut vide = tous ; un statut inconnu est refusé sur le champ {@code statut}. */
    public static CriteresRegistre criteres(String recherche, String statut) {
        return new CriteresRegistre(Optional.of(recherche), statut.isBlank() ? Optional.empty() : Optional.of(statut(statut)));
    }

    private static CriteresRegistre.Statut statut(String statut) {
        return Arrays.stream(CriteresRegistre.Statut.values()).filter(valeur -> valeur.name().equals(statut)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("statut", STATUT_INCONNU));
    }

    public static LocataireReponse reponse(LocataireVue vue) {
        return new LocataireReponse(vue.id(), vue.code(), vue.nom(), vue.languesActives(), vue.fuseauHoraire(),
                vue.administrateurInitial(), vue.estActif() ? ACTIF : SUSPENDU, vue.motifSuspension().orElse(null));
    }

    public static PageReponse<LocataireReponse> page(Page<LocataireVue> page) {
        return new PageReponse<>(page.elements().stream().map(LocataireMappeur::reponse).toList(), page.page(),
                page.taille(), page.total(), page.totalPages());
    }
}

package ca.vinaitsolution.pci.retention.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.retention.application.commande.DefinirDureesCommande;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Fixe les durées de conservation du tenant (MT-08 b, règles 1 et 4) : catégorie du code, durée dans ses bornes. */
public class DefinirDureesGestionnaire {

    static final String CATEGORIE_INCONNUE = "retention.categorie-inconnue";
    static final String DUREE_HORS_BORNES = "retention.duree-hors-bornes";

    private final DureesRetentionRepository politiques;

    public DefinirDureesGestionnaire(DureesRetentionRepository politiques) {
        this.politiques = politiques;
    }

    @ModificationConfiguration(domaine = "retention.politique.definir")
    public void traiter(DefinirDureesCommande commande) {
        List<ErreurChamp> erreurs = commande.durees().entrySet().stream()
                .flatMap(entree -> erreur(entree.getKey(), entree.getValue()).stream())
                .sorted(Comparator.comparing(ErreurChamp::champ)).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        politiques.enregistrer(new DureesRetention(commande.locataire(), commande.durees().entrySet().stream()
                .collect(Collectors.toMap(entree -> CategorieRetention.valueOf(entree.getKey()), entree -> entree.getValue()))));
    }

    private static Optional<ErreurChamp> erreur(String nom, Integer jours) {
        String champ = "durees." + nom;
        Optional<CategorieRetention> categorie = CategorieRetention.parNom(nom);
        if (categorie.isEmpty()) {
            return Optional.of(new ErreurChamp(champ, CATEGORIE_INCONNUE));
        }
        return jours != null && categorie.get().admet(jours) ? Optional.empty() : Optional.of(new ErreurChamp(champ, DUREE_HORS_BORNES));
    }
}

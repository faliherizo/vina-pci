package ca.vinaitsolution.pci.evenement.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.vue.ChampVue;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Contrôle des valeurs d'un événement selon la version publiée de son formulaire (MT-06 b, règle 4, CA-2) : obligatoire, type,
 * longueur, bornes, valeur en vigueur du catalogue, aucun champ inconnu ; une erreur par champ ({@code valeurs.<code>}).
 */
public class ControleValeursGestionnaire {

    static final String REQUISE = "evenement.valeur.requise";
    static final String TROP_LONGUE = "evenement.valeur.trop-longue";
    static final String NOMBRE_INVALIDE = "evenement.valeur.nombre-invalide";
    static final String HORS_BORNES = "evenement.valeur.hors-bornes";
    static final String DATE_INVALIDE = "evenement.valeur.date-invalide";
    static final String BOOLEEN_INVALIDE = "evenement.valeur.booleen-invalide";
    static final String HORS_LISTE = "evenement.valeur.hors-liste";
    static final String CHAMP_INCONNU = "evenement.valeur.champ-inconnu";
    static final int LONGUEUR_PAR_DEFAUT = 2000;

    private final ValeursCatalogue catalogues;

    public ControleValeursGestionnaire(ValeursCatalogue catalogues) {
        this.catalogues = catalogues;
    }

    public List<ErreurChamp> erreurs(LocataireId locataire, FormulairePublieVue formulaire, Map<String, String> valeurs) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        Set<String> codes = Set.copyOf(formulaire.champs().stream().map(ChampVue::code).toList());
        valeurs.keySet().stream().filter(code -> !codes.contains(code)).sorted()
                .forEach(code -> erreurs.add(new ErreurChamp("valeurs." + code, CHAMP_INCONNU)));
        formulaire.champs().forEach(champ -> erreur(locataire, champ, Optional.ofNullable(valeurs.get(champ.code())).map(String::strip)
                .filter(texte -> !texte.isEmpty())).ifPresent(code -> erreurs.add(new ErreurChamp("valeurs." + champ.code(), code))));
        return erreurs;
    }

    private Optional<String> erreur(LocataireId locataire, ChampVue champ, Optional<String> valeur) {
        if (valeur.isEmpty()) {
            return champ.estObligatoire() ? Optional.of(REQUISE) : Optional.empty();
        }
        String texte = valeur.get();
        return switch (champ.type()) {
            case "TEXTE" -> texte.length() > champ.longueurMaximale().orElse(LONGUEUR_PAR_DEFAUT) ? Optional.of(TROP_LONGUE) : Optional.empty();
            case "NOMBRE" -> erreurNombre(champ, texte);
            case "DATE" -> estDate(texte) ? Optional.empty() : Optional.of(DATE_INVALIDE);
            case "BOOLEEN" -> "true".equals(texte) || "false".equals(texte) ? Optional.empty() : Optional.of(BOOLEEN_INVALIDE);
            default -> enVigueur(locataire, champ).contains(texte) ? Optional.empty() : Optional.of(HORS_LISTE);
        };
    }

    private static Optional<String> erreurNombre(ChampVue champ, String texte) {
        Optional<BigDecimal> nombre = nombre(texte);
        if (nombre.isEmpty()) {
            return Optional.of(NOMBRE_INVALIDE);
        }
        boolean sousMinimum = champ.minimum().filter(minimum -> nombre.get().compareTo(minimum) < 0).isPresent();
        boolean surMaximum = champ.maximum().filter(maximum -> nombre.get().compareTo(maximum) > 0).isPresent();
        return sousMinimum || surMaximum ? Optional.of(HORS_BORNES) : Optional.empty();
    }

    private static Optional<BigDecimal> nombre(String texte) {
        try {
            return Optional.of(new BigDecimal(texte));
        } catch (NumberFormatException invalide) {
            return Optional.empty();
        }
    }

    private static boolean estDate(String texte) {
        try {
            LocalDate.parse(texte);
            return true;
        } catch (DateTimeParseException invalide) {
            return false;
        }
    }

    private Set<String> enVigueur(LocataireId locataire, ChampVue champ) {
        return Set.copyOf(champ.catalogue().map(catalogue -> catalogues.valeurs(locataire, catalogue.toString())).orElse(List.of()).stream()
                .filter(ValeurCatalogueVue::estEnVigueur).map(valeur -> valeur.id().toString()).toList());
    }
}

package ca.vinaitsolution.pci.retention.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Durées de conservation du tenant, en jours, par catégorie (MT-08 b, règle 1) : aucune par défaut, chacune dans ses bornes. */
public record DureesRetention(LocataireId locataire, Map<CategorieRetention, Integer> durees) {

    public DureesRetention {
        Objects.requireNonNull(locataire, "locataire");
        durees = Map.copyOf(durees);
        if (durees.entrySet().stream().anyMatch(entree -> !entree.getKey().admet(entree.getValue()))) {
            throw new IllegalArgumentException("durée hors bornes");
        }
    }

    public static DureesRetention aucune(LocataireId locataire) {
        return new DureesRetention(locataire, Map.of());
    }

    /** Date avant laquelle la catégorie se purge, ou rien si le tenant n'a pas fixé sa durée (règle 2). */
    public Optional<Instant> limite(CategorieRetention categorie, Instant maintenant) {
        return Optional.ofNullable(durees.get(categorie)).map(jours -> maintenant.minus(Duration.ofDays(jours)));
    }
}

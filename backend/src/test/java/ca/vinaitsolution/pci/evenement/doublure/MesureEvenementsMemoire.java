package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Rapport des événements en mémoire, lu sur les événements d'une {@link EvenementMemoire} : même contrat que l'adaptateur PostgreSQL.
 * Les identifiants sont départagés sur leur forme canonique, comme l'ordre des octets du type {@code uuid} de PostgreSQL
 * ({@code UUID#compareTo} compare des entiers signés et inverserait les identifiants dont le premier bit est levé).
 */
public final class MesureEvenementsMemoire implements MesureEvenements {

    private static final Comparator<Optional<String>> ABSENTE_EN_DERNIER =
            Comparator.comparing(valeur -> valeur.orElse(null), Comparator.nullsLast(Comparator.naturalOrder()));

    private final EvenementMemoire source;

    public MesureEvenementsMemoire(EvenementMemoire source) {
        this.source = source;
    }

    @Override
    public List<CompteValeurVue> repartition(LocataireId locataire, CriteresRapportEvenements criteres) {
        Function<EvenementPatient, Optional<String>> valeur = evenement -> Optional.ofNullable(evenement.valeurs().get(criteres.champ()));
        return retenus(locataire, criteres).collect(Collectors.groupingBy(valeur, Collectors.counting())).entrySet().stream()
                .map(compte -> new CompteValeurVue(compte.getKey(), compte.getValue()))
                .sorted(Comparator.comparingLong(CompteValeurVue::nombre).reversed().thenComparing(CompteValeurVue::valeur, ABSENTE_EN_DERNIER))
                .limit(VALEURS_MAXIMALES).toList();
    }

    @Override
    public Page<EvenementRapporteVue> detail(LocataireId locataire, CriteresRapportEvenements criteres) {
        List<EvenementRapporteVue> tous = retenus(locataire, criteres)
                .sorted(Comparator.comparing((EvenementPatient evenement) -> evenement.contexte().moment()).reversed()
                        .thenComparing(evenement -> evenement.id().valeur().toString()))
                .map(evenement -> vue(evenement, criteres.champ())).toList();
        return new Page<>(tous.stream().skip(criteres.pagination().decalage()).limit(criteres.pagination().taille()).toList(),
                criteres.pagination().page(), criteres.pagination().taille(), tous.size());
    }

    private Stream<EvenementPatient> retenus(LocataireId locataire, CriteresRapportEvenements criteres) {
        LocalDateTime debut = criteres.debut().atStartOfDay();
        LocalDateTime apres = criteres.fin().plusDays(1).atStartOfDay();
        return source.evenements().stream().filter(evenement -> evenement.locataire().equals(locataire)
                && evenement.contexte().formulaire().id().equals(criteres.formulaire())
                && evenement.contexte().installation().valeur().equals(criteres.installation())
                && !evenement.contexte().moment().isBefore(debut) && evenement.contexte().moment().isBefore(apres));
    }

    private static EvenementRapporteVue vue(EvenementPatient evenement, String champ) {
        return new EvenementRapporteVue(evenement.id().valeur(), evenement.contexte().patient().valeur(),
                evenement.contexte().installation().valeur(), evenement.contexte().moment(), Optional.ofNullable(evenement.valeurs().get(champ)));
    }
}

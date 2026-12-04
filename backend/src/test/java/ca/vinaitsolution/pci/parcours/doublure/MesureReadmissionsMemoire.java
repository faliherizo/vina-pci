package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Réadmissions en mémoire, lues sur les séjours d'un {@link SejourRepositoryMemoire} : même contrat que l'adaptateur PostgreSQL, admissions
 * programmées exclues comprises (ST-33). Les
 * identifiants sont départagés sur leur forme canonique, comme l'ordre du type {@code uuid} de PostgreSQL (et non {@code UUID#compareTo}).
 */
public final class MesureReadmissionsMemoire implements MesureReadmissions {

    private final SejourRepositoryMemoire sejours;

    public MesureReadmissionsMemoire(SejourRepositoryMemoire sejours) {
        this.sejours = sejours;
    }

    @Override
    public long sejoursIndex(LocataireId locataire, CriteresReadmission criteres) {
        return index(locataire, criteres).count();
    }

    @Override
    public long readmissions(LocataireId locataire, CriteresReadmission criteres) {
        return appariements(locataire, criteres).size();
    }

    @Override
    public Page<ReadmissionVue> detail(LocataireId locataire, CriteresReadmission criteres) {
        List<ReadmissionVue> toutes = appariements(locataire, criteres);
        return new Page<>(toutes.stream().skip(criteres.pagination().decalage()).limit(criteres.pagination().taille()).toList(),
                criteres.pagination().page(), criteres.pagination().taille(), toutes.size());
    }

    private Stream<Sejour> index(LocataireId locataire, CriteresReadmission criteres) {
        LocalDateTime debut = criteres.debut().atStartOfDay();
        LocalDateTime apres = criteres.fin().plusDays(1).atStartOfDay();
        return sejours.tous().stream().filter(sejour -> sejour.locataire().equals(locataire)
                && sejour.contexte().installation().valeur().equals(criteres.installation())
                && sejour.sortie().filter(sortie -> !sortie.isBefore(debut) && sortie.isBefore(apres)).isPresent());
    }

    private List<ReadmissionVue> appariements(LocataireId locataire, CriteresReadmission criteres) {
        return index(locataire, criteres)
                .sorted(Comparator.comparing((Sejour sejour) -> sejour.sortie().orElseThrow()).reversed().thenComparing(MesureReadmissionsMemoire::cle))
                .flatMap(sejour -> premiereReadmission(sejour, criteres).map(readmission -> vue(sejour, readmission)).stream())
                .toList();
    }

    @Override
    public List<TypeAdmissionVue> typesAdmission(LocataireId locataire) {
        return sejours.tous().stream().filter(sejour -> sejour.locataire().equals(locataire))
                .flatMap(sejour -> sejour.clinique().typeAdmission().stream())
                .map(type -> new TypeAdmissionVue(type.systeme(), type.code())).distinct()
                .sorted(Comparator.comparing(TypeAdmissionVue::systeme).thenComparing(TypeAdmissionVue::code))
                .limit(ReferentielBorne.MAXIMUM).toList();
    }

    private Optional<Sejour> premiereReadmission(Sejour index, CriteresReadmission criteres) {
        LocalDateTime sortie = index.sortie().orElseThrow();
        return sejours.tous().stream().filter(sejour -> sejour.locataire().equals(index.locataire())
                        && sejour.contexte().patient().equals(index.contexte().patient()) && !sejour.id().equals(index.id())
                        && admission(sejour).isAfter(sortie) && !admission(sejour).isAfter(sortie.plusDays(criteres.delaiJours()))
                        && !estProgrammee(sejour, criteres.programmees()))
                .min(Comparator.comparing(MesureReadmissionsMemoire::admission).thenComparing(MesureReadmissionsMemoire::cle));
    }

    /** ST-33 : admission d'un type tenu pour programmé ; une admission sans type ne l'est jamais. */
    private static boolean estProgrammee(Sejour sejour, Set<TypeAdmissionVue> programmees) {
        return sejour.clinique().typeAdmission().map(type -> new TypeAdmissionVue(type.systeme(), type.code()))
                .filter(programmees::contains).isPresent();
    }

    private static ReadmissionVue vue(Sejour index, Sejour readmission) {
        LocalDateTime sortie = index.sortie().orElseThrow();
        return new ReadmissionVue(index.id().valeur(), index.contexte().numero().valeur(), sortie, index.contexte().patient().valeur(),
                Optional.of(readmission.id().valeur()), Optional.of(readmission.contexte().installation().valeur()), admission(readmission),
                ChronoUnit.DAYS.between(sortie.toLocalDate(), admission(readmission).toLocalDate()));
    }

    private static LocalDateTime admission(Sejour sejour) {
        return sejour.historique().mouvements().getFirst().debut();
    }

    private static String cle(Sejour sejour) {
        return sejour.id().valeur().toString();
    }
}

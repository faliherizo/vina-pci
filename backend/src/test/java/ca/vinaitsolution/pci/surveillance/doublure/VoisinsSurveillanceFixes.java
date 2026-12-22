package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Doublures des ports voisins de la surveillance : catalogues, laboratoire, séjours, historique des résultats. */
public final class VoisinsSurveillanceFixes implements CataloguesLaboratoire, ValeursCatalogue, RepertoireSejours,
        HistoriqueResultats {

    private final Map<String, List<ValeurCatalogueVue>> valeurs = new HashMap<>();
    private final List<CatalogueVue> catalogues = new ArrayList<>();
    private final Map<String, SejourRefVue> sejours = new HashMap<>();
    private final Map<String, LocalDateTime> sorties = new HashMap<>();
    private final List<ResultatHistoriqueVue> historique = new ArrayList<>();
    private final Map<String, UUID> correspondances = new HashMap<>();
    private Optional<String> organismes = Optional.empty();
    private Optional<String> specimens = Optional.empty();

    public UUID catalogue(String code) {
        UUID id = UUID.randomUUID();
        catalogues.add(new CatalogueVue(id, code, Map.of("fr-CA", code)));
        valeurs.put(id.toString(), new ArrayList<>());
        return id;
    }

    public void valeur(UUID catalogue, UUID valeur, boolean enVigueur) {
        valeur(catalogue, valeur, "V", enVigueur);
    }

    /** Valeur de ce code (ST-31 : le jeu de référence désigne les valeurs par leur code). */
    public void valeur(UUID catalogue, UUID valeur, String code, boolean enVigueur) {
        valeurs.get(catalogue.toString()).add(new ValeurCatalogueVue(valeur, catalogue, code, Map.of("fr-CA", code), 1,
                LocalDate.parse("2020-01-01"), Optional.empty(), enVigueur, false));
    }

    public void laboratoire(UUID catalogueOrganismes, UUID catalogueSpecimens) {
        organismes = Optional.of(catalogueOrganismes.toString());
        specimens = Optional.of(catalogueSpecimens.toString());
    }

    public void sejour(UUID id, UUID installation, LocalDateTime admisLe) {
        sejours.put(id.toString(), new SejourRefVue(id, UUID.randomUUID(), installation, admisLe));
    }

    /** Correspondance MT-04 : ce code du système source vaut cette valeur dans ce catalogue (ST-49). */
    public void correspondance(UUID catalogue, String systeme, String code, UUID valeur) {
        correspondances.put(catalogue + "|" + systeme + "|" + code, valeur);
    }

    public void historique(ResultatHistoriqueVue resultat) {
        historique.add(resultat);
    }

    @Override
    public Optional<String> catalogueOrganismes(LocataireId locataire) {
        return organismes;
    }

    @Override
    public Optional<String> catalogueSpecimens(LocataireId locataire) {
        return specimens;
    }

    @Override
    public List<CatalogueVue> catalogues(LocataireId locataire) {
        return List.copyOf(catalogues);
    }

    @Override
    public Optional<CatalogueVue> catalogue(LocataireId locataire, String catalogueId) {
        return catalogues.stream().filter(catalogue -> catalogue.id().toString().equals(catalogueId)).findFirst();
    }

    @Override
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String catalogueId) {
        return List.copyOf(valeurs.getOrDefault(catalogueId, List.of()));
    }

    @Override
    public Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, String catalogueId, String systemeSource,
                                                 String codeSource) {
        return Optional.ofNullable(correspondances.get(catalogueId + "|" + systemeSource + "|" + codeSource))
                .map(valeur -> new ValeurCatalogueVue(valeur, UUID.fromString(catalogueId), codeSource, Map.of("fr-CA", codeSource), 1,
                        LocalDate.parse("2020-01-01"), Optional.empty(), true, false));
    }

    @Override
    public Optional<SejourRefVue> parNumero(LocataireId locataire, String installationId, String numeroVisite) {
        return Optional.empty();
    }

    @Override
    public Optional<SejourRefVue> parId(LocataireId locataire, String sejourId) {
        return Optional.ofNullable(sejours.get(sejourId));
    }

    /** Séjour d'un patient connu, admis à ce moment et toujours en cours (ST-17). */
    public UUID sejourDe(UUID patient, UUID installation, LocalDateTime admisLe) {
        UUID id = UUID.randomUUID();
        sejours.put(id.toString(), new SejourRefVue(id, patient, installation, admisLe));
        return id;
    }

    /** Séjour terminé : il n'est plus en cours à compter de sa sortie. */
    public UUID sejourSorti(UUID patient, UUID installation, LocalDateTime admisLe, LocalDateTime sortiLe) {
        UUID id = sejourDe(patient, installation, admisLe);
        sorties.put(id.toString(), sortiLe);
        return id;
    }

    @Override
    public Optional<SejourRefVue> enCoursLe(LocataireId locataire, String patientId, LocalDateTime moment) {
        return sejours.values().stream().filter(sejour -> sejour.patientId().toString().equals(patientId))
                .filter(sejour -> !sejour.admisLe().isAfter(moment))
                .filter(sejour -> Optional.ofNullable(sorties.get(sejour.id().toString())).filter(sortie -> !sortie.isAfter(moment)).isEmpty())
                .max(Comparator.comparing(SejourRefVue::admisLe));
    }

    @Override
    public List<ResultatHistoriqueVue> prelevesEntre(LocataireId locataire, LocalDateTime debut, LocalDateTime fin, int limite) {
        return historique.stream().filter(resultat -> !resultat.preleveLe().isBefore(debut) && resultat.preleveLe().isBefore(fin))
                .limit(limite).toList();
    }

    @Override
    public Map<UUID, List<UUID>> organismes(LocataireId locataire, Set<UUID> resultats) {
        return historique.stream().filter(resultat -> resultats.contains(resultat.resultat()))
                .collect(Collectors.toMap(ResultatHistoriqueVue::resultat, ResultatHistoriqueVue::organismes, (premier, second) -> second));
    }
}

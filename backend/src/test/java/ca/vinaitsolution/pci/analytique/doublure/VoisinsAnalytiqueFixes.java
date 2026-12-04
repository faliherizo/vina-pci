package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireDenominateurs;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasResultatVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteInstallationVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourJourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CompteSejourVue;
import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Ports publiés des modules voisins, fixés par le test : cas (surveillance, sans égard au programme), dénominateurs (exposition),
 * identités (patient), événements publiés. Les filtres et les lectures reçus sont consignés pour les assertions.
 */
public final class VoisinsAnalytiqueFixes implements StatistiquesCas, RepertoireDenominateurs, IdentitesPatients, PublicateurEvenements {

    private final List<CasListeVue> cas = new ArrayList<>();
    private final Map<UUID, IdentiteVue> identites = new HashMap<>();
    private final Map<String, Long> expositions = new HashMap<>();
    private final List<FiltreStatistiquesVue> filtres = new ArrayList<>();
    private final List<EvenementDomaine> evenements = new ArrayList<>();
    private Optional<String> programmes = Optional.empty();
    private Optional<String> etats = Optional.empty();
    private long patientsJours;
    private final Map<String, Long> patientsJoursParInstallation = new HashMap<>();
    private final Map<UUID, UUID> sejoursDesCas = new HashMap<>();
    private final Map<UUID, UUID> resultatsDesCas = new HashMap<>();

    public void cas(CasListeVue ligne) {
        cas.add(ligne);
    }

    /** Rattache un cas déjà fixé à un séjour (ST-16 b) ; un cas non rattaché est « sans séjour ». */
    public void sejourDuCas(UUID cas, UUID sejour) {
        sejoursDesCas.put(cas, sejour);
    }

    /** Rattache un cas déjà fixé au résultat qui l'a déclenché (ST-24) ; un cas non rattaché est « déclaré ». */
    public void resultatDuCas(UUID cas, UUID resultat) {
        resultatsDesCas.put(cas, resultat);
    }

    public void identite(IdentiteVue identite) {
        identites.put(identite.id(), identite);
    }

    public void denominateurs(long jours, String typeExposition, long exposition) {
        patientsJours = jours;
        expositions.put(typeExposition, exposition);
    }

    /** ST-36 : patients-jours propres à une installation ; les autres gardent ceux de {@link #denominateurs}. */
    public void patientsJours(UUID installation, long jours) {
        patientsJoursParInstallation.put(installation.toString(), jours);
    }

    public void catalogues(UUID catalogueProgrammes, UUID catalogueEtats) {
        programmes = Optional.of(catalogueProgrammes.toString());
        etats = Optional.of(catalogueEtats.toString());
    }

    public List<FiltreStatistiquesVue> filtres() {
        return List.copyOf(filtres);
    }

    public List<EvenementDomaine> evenements() {
        return List.copyOf(evenements);
    }

    @Override
    public long compter(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etatsRetenus) {
        return retenus(filtre).filter(ligne -> etatsRetenus.isEmpty() || ligne.etatId().filter(etatsRetenus::contains).isPresent()).count();
    }

    @Override
    public List<CompteSejourVue> parSejour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etatsRetenus) {
        return retenus(filtre).filter(ligne -> etatsRetenus.isEmpty() || ligne.etatId().filter(etatsRetenus::contains).isPresent())
                .collect(Collectors.groupingBy(ligne -> Optional.ofNullable(sejoursDesCas.get(ligne.casId())), Collectors.counting()))
                .entrySet().stream().map(entree -> new CompteSejourVue(entree.getKey(), entree.getValue())).toList();
    }

    @Override
    public List<CompteSejourJourVue> parSejourEtJour(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etatsRetenus) {
        return retenus(filtre).filter(ligne -> etatsRetenus.isEmpty() || ligne.etatId().filter(etatsRetenus::contains).isPresent())
                .collect(Collectors.groupingBy(ligne -> Map.entry(Optional.ofNullable(sejoursDesCas.get(ligne.casId())), ligne.debut()),
                        Collectors.counting()))
                .entrySet().stream().map(entree -> new CompteSejourJourVue(entree.getKey().getKey(), entree.getKey().getValue(),
                        entree.getValue())).toList();
    }

    @Override
    public List<CompteJourVue> parJour(LocataireId locataire, FiltreStatistiquesVue filtre) {
        return retenus(filtre).collect(Collectors.groupingBy(CasListeVue::debut, Collectors.counting())).entrySet().stream()
                .map(entree -> new CompteJourVue(entree.getKey(), entree.getValue())).toList();
    }

    @Override
    public List<CompteInstallationVue> parInstallation(LocataireId locataire, FiltreStatistiquesVue filtre) {
        return retenus(filtre).flatMap(ligne -> ligne.installationId().stream()).collect(Collectors.groupingBy(Function.identity(),
                Collectors.counting())).entrySet().stream().map(entree -> new CompteInstallationVue(entree.getKey(), entree.getValue()))
                .toList();
    }

    @Override
    public List<CasResultatVue> resultatsDeclencheurs(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etatsRetenus, int borne) {
        return casRetenus(locataire, filtre, etatsRetenus, borne).stream()
                .map(ligne -> new CasResultatVue(ligne.casId(), Optional.ofNullable(resultatsDesCas.get(ligne.casId())))).toList();
    }

    @Override
    public List<CasListeVue> casRetenus(LocataireId locataire, FiltreStatistiquesVue filtre, Set<UUID> etatsRetenus, int borne) {
        return retenus(filtre).filter(ligne -> etatsRetenus.isEmpty() || ligne.etatId().filter(etatsRetenus::contains).isPresent())
                .limit(borne).toList();
    }

    @Override
    public List<CasListeVue> liste(LocataireId locataire, FiltreStatistiquesVue filtre, int borne) {
        return retenus(filtre).limit(borne).toList();
    }

    @Override
    public Optional<String> catalogueProgrammes(LocataireId locataire) {
        return programmes;
    }

    @Override
    public Optional<String> catalogueEtats(LocataireId locataire) {
        return etats;
    }

    @Override
    public long patientsJours(LocataireId locataire, PeriodeDenominateurVue periode) {
        return patientsJoursParInstallation.getOrDefault(periode.installationId(), patientsJours);
    }

    @Override
    public long exposition(LocataireId locataire, PeriodeDenominateurVue periode, String typeId) {
        return expositions.getOrDefault(typeId, 0L);
    }

    @Override
    public List<IdentiteVue> identites(LocataireId locataire, Set<String> patients) {
        return patients.stream().map(UUID::fromString).map(identites::get).filter(Objects::nonNull).toList();
    }

    @Override
    public void publier(EvenementDomaine evenement) {
        evenements.add(evenement);
    }

    private Stream<CasListeVue> retenus(FiltreStatistiquesVue filtre) {
        filtres.add(filtre);
        return cas.stream().filter(ligne -> !ligne.debut().isBefore(filtre.debut()) && !ligne.debut().isAfter(filtre.fin()))
                .filter(ligne -> filtre.installations().map(lieux -> ligne.installationId().filter(lieux::contains).isPresent())
                        .orElse(true));
    }
}

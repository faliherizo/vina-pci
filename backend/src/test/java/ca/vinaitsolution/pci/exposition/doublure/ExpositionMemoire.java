package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionIntrouvable;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Doublure en mémoire des ports du module ; mêmes contrats que les adaptateurs JPA, cumuls compris (ExpositionRepositoryContrat). */
public final class ExpositionMemoire implements ExpositionRepository, ParametresExpositionRepository, ExpositionLecture {

    private final Map<ExpositionId, Exposition> expositions = new LinkedHashMap<>();
    private final Map<LocataireId, ParametresExposition> parametres = new HashMap<>();

    /** Copies des expositions enregistrées (lecture des doublures voisines, ST-21). */
    public List<Exposition> toutes() {
        return expositions.values().stream().map(ExpositionMemoire::copie).toList();
    }

    @Override
    public void ajouter(Exposition exposition) {
        expositions.put(exposition.id(), copie(exposition));
    }

    @Override
    public Optional<Exposition> charger(LocataireId locataire, ExpositionId exposition) {
        return Optional.ofNullable(expositions.get(exposition)).filter(trouvee -> trouvee.locataire().equals(locataire))
                .map(ExpositionMemoire::copie);
    }

    @Override
    public void mettreAJour(Exposition exposition) {
        charger(exposition.locataire(), exposition.id()).orElseThrow(ExpositionIntrouvable::new);
        expositions.put(exposition.id(), copie(exposition));
    }

    @Override
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut) {
        return expositions.values().stream().filter(exposition -> exposition.locataire().equals(locataire))
                .map(Exposition::declaration)
                .anyMatch(declaration -> declaration.patient().equals(patient) && declaration.type().equals(type)
                        && declaration.debut().equals(debut));
    }

    @Override
    public ParametresExposition charger(LocataireId locataire) {
        return Optional.ofNullable(parametres.get(locataire))
                .map(stockes -> new ParametresExposition(locataire, stockes.types(), stockes.denombrements()))
                .orElseGet(() -> ParametresExposition.initiaux(locataire));
    }

    @Override
    public void enregistrer(ParametresExposition courants) {
        parametres.put(courants.locataire(), new ParametresExposition(courants.locataire(), courants.types(), courants.denombrements()));
    }

    @Override
    public Page<ExpositionVue> duPatient(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination) {
        List<ExpositionVue> retenues = expositions.values().stream().filter(exposition -> exposition.locataire().equals(locataire)
                        && dossiers.contains(exposition.declaration().patient()))
                .sorted(Comparator.comparing((Exposition exposition) -> exposition.declaration().debut()).reversed())
                .map(ExpositionMemoire::vue).toList();
        int debut = (pagination.page() - 1) * pagination.taille();
        return new Page<>(retenues.subList(Math.min(debut, retenues.size()), Math.min(debut + pagination.taille(), retenues.size())),
                pagination.page(), pagination.taille(), retenues.size());
    }

    /** Même sélection que la requête SQL : commencée avant le lendemain de la période, non retirée avant son premier jour. */
    @Override
    public List<CumulVue> cumuls(LocataireId locataire, InstallationRef installation, Periode periode) {
        Map<ValeurRef, List<Exposition>> parType = expositions.values().stream()
                .filter(exposition -> exposition.locataire().equals(locataire) && exposition.declaration().installation().equals(installation))
                .filter(exposition -> !exposition.declaration().debut().toLocalDate().isAfter(periode.fin()))
                .filter(exposition -> exposition.finLe().map(fin -> !fin.isBefore(periode.debut())).orElse(true))
                .collect(Collectors.groupingBy(exposition -> exposition.declaration().type()));
        return parType.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparing(ValeurRef::valeur)))
                .map(entree -> new CumulVue(entree.getKey().valeur(), entree.getValue().stream().mapToLong(exposition -> exposition.joursDans(periode)).sum(),
                        entree.getValue().stream().filter(exposition -> exposition.commenceDans(periode)).count())).toList();
    }

    private static ExpositionVue vue(Exposition exposition) {
        Exposition.Declaration declaration = exposition.declaration();
        return new ExpositionVue(exposition.id().valeur(), declaration.patient().valeur(),
                new ExpositionVue.Lieu(declaration.type().valeur(), declaration.installation().valeur()),
                new ExpositionVue.Periode(declaration.debut(), exposition.retrait().map(Exposition.Retrait::fin)),
                new ExpositionVue.Trace(declaration.origine().provenance().name(), declaration.origine().signature().auteur().sujet(),
                        declaration.origine().signature().le()), new ExpositionVue.Precisions(
                exposition.precisions().chirurgien().map(chirurgien -> chirurgien.code()), Optional.empty(),
                exposition.precisions().typeChirurgie()));
    }

    private static Exposition copie(Exposition original) {
        Exposition copie = new Exposition(new Exposition.Identite(original.id(), original.locataire()), original.declaration(), original.retrait());
        copie.preciser(original.precisions());
        return copie;
    }
}

package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure en mémoire des clés d'extraction, soumise au même contrat que l'adaptateur JPA. */
public class CleExtractionMemoire implements CleExtractionRepository, ClesExtractionLecture {

    private record Cle(LocataireId locataire, CleExtractionId id) {
    }

    private final Map<Cle, CleExtraction> cles = new LinkedHashMap<>();

    @Override
    public void ajouter(CleExtraction cle) {
        cles.put(new Cle(cle.emission().locataire(), cle.id()), copie(cle));
    }

    @Override
    public Optional<CleExtraction> charger(LocataireId locataire, CleExtractionId cle) {
        return Optional.ofNullable(cles.get(new Cle(locataire, cle))).map(CleExtractionMemoire::copie);
    }

    @Override
    public void mettreAJour(CleExtraction cle) {
        Cle cleMemoire = new Cle(cle.emission().locataire(), cle.id());
        if (!cles.containsKey(cleMemoire)) {
            throw new CleExtractionIntrouvable();
        }
        cles.put(cleMemoire, copie(cle));
    }

    @Override
    public Page<CleExtractionVue> duProprietaire(LocataireId locataire, Acteur proprietaire, Pagination pagination) {
        List<CleExtractionVue> toutes = new ArrayList<>(cles.values().stream()
                .filter(cle -> cle.emission().locataire().equals(locataire) && cle.emission().proprietaire().equals(proprietaire))
                .sorted(Comparator.comparing((CleExtraction cle) -> cle.emission().emiseLe()).reversed()
                        .thenComparing(cle -> cle.id().valeur()))
                .map(cle -> new CleExtractionVue(cle.id().valeur(), cle.emission().libelle().valeur(), cle.emission().emiseLe(),
                        cle.emission().expireLe(), cle.usage().revoqueeLe(), cle.usage().derniereUtilisation()))
                .toList());
        return new Page<>(toutes.stream().skip(pagination.decalage()).limit(pagination.taille()).toList(), pagination.page(),
                pagination.taille(), toutes.size());
    }

    private static CleExtraction copie(CleExtraction cle) {
        return new CleExtraction(cle.id(), cle.emission(), cle.empreinte(), cle.usage());
    }
}

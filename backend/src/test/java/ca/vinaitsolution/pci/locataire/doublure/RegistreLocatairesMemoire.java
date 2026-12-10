package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

/** Doublure de lecture du registre des tenants, paginée comme l'adaptateur. */
public class RegistreLocatairesMemoire implements LocataireLecture, EtatsLocatairesLecture {

    private final List<LocataireVue> locataires = new ArrayList<>();
    private final Map<UUID, Set<String>> inactifs = new HashMap<>();

    /** Inscrit un tenant actif ou suspendu ; rend son identifiant. */
    public LocataireId inscrire(String code, boolean estActif) {
        UUID id = UUID.randomUUID();
        locataires.add(new LocataireVue(id, code, "Tenant " + code, List.of("fr-CA"), "America/Toronto", "admin",
                estActif ? Optional.empty() : Optional.of("Contrat suspendu")));
        return new LocataireId(id);
    }

    /** Inscrit un tenant de ce code et de ce nom, suspendu ou non, ces modules désactivés ; rend son identifiant. */
    public LocataireId inscrire(String code, String nom, boolean estActif, Set<String> modulesInactifs) {
        UUID id = UUID.randomUUID();
        locataires.add(new LocataireVue(id, code, nom, List.of("fr-CA"), "America/Toronto", "admin",
                estActif ? Optional.empty() : Optional.of("Contrat suspendu")));
        inactifs.put(id, Set.copyOf(modulesInactifs));
        return new LocataireId(id);
    }

    @Override
    public Page<EtatLocataireVue> etats(Pagination pagination) {
        List<EtatLocataireVue> elements = locataires.stream().sorted(Comparator.comparing(LocataireVue::code))
                .skip(pagination.decalage()).limit(pagination.taille())
                .map(vue -> new EtatLocataireVue(vue.id(), vue.code(), vue.nom(), vue.estActif(), inactifs.getOrDefault(vue.id(), Set.of())))
                .toList();
        return new Page<>(elements, pagination.page(), pagination.taille(), locataires.size());
    }

    /** Inscrit ce nombre de tenants actifs (plus d'une page du registre). */
    public void inscrireActifs(int nombre) {
        IntStream.range(0, nombre).forEach(rang -> inscrire("lot-" + rang, true));
    }

    @Override
    public Page<LocataireVue> lister(Pagination pagination, CriteresRegistre criteres) {
        List<LocataireVue> retenus = locataires.stream().filter(vue -> retient(vue, criteres))
                .sorted(Comparator.comparing(LocataireVue::code)).toList();
        List<LocataireVue> elements = retenus.stream().skip(pagination.decalage()).limit(pagination.taille()).toList();
        return new Page<>(elements, pagination.page(), pagination.taille(), retenus.size());
    }

    private static boolean retient(LocataireVue vue, CriteresRegistre criteres) {
        boolean texte = criteres.recherche().map(motif -> motif.toLowerCase(Locale.ROOT))
                .map(motif -> vue.code().toLowerCase(Locale.ROOT).contains(motif) || vue.nom().toLowerCase(Locale.ROOT).contains(motif))
                .orElse(true);
        boolean statut = criteres.statut().map(attendu -> (attendu == CriteresRegistre.Statut.ACTIF) == vue.estActif()).orElse(true);
        return texte && statut;
    }

    @Override
    public Optional<LocataireVue> parIdentifiant(LocataireId id) {
        return locataires.stream().filter(vue -> vue.id().equals(id.valeur())).findFirst();
    }
}

package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doublure des avis d'arrêt (ST-41) : mêmes garanties que l'adaptateur JPA et la RLS (suite de contrat). */
public class AvisArretMemoire implements AvisArretRepository, AvisArretLecture, ArretsEnVigueurLecture {

    private static final Comparator<AvisArret> PLUS_RECENTS = Comparator.comparing((AvisArret avis) -> avis.contenu().periode().debut())
            .reversed().thenComparing(avis -> avis.id().valeur());

    private final Map<AvisArretId, AvisArret> avis = new HashMap<>();

    @Override
    public void ajouter(AvisArret publie) {
        avis.put(publie.id(), copie(publie));
    }

    @Override
    public void mettreAJour(AvisArret modifie) {
        if (!avis.containsKey(modifie.id())) {
            throw new AvisArretIntrouvable();
        }
        avis.put(modifie.id(), copie(modifie));
    }

    @Override
    public Optional<AvisArret> charger(AvisArretId id) {
        return Optional.ofNullable(avis.get(id)).map(AvisArretMemoire::copie);
    }

    @Override
    public Page<AvisArretVue> lister(Pagination pagination) {
        List<AvisArretVue> tries = avis.values().stream().sorted(PLUS_RECENTS).map(AvisArretMemoire::vue).toList();
        List<AvisArretVue> page = tries.stream().skip(pagination.decalage()).limit(pagination.taille()).toList();
        return new Page<>(page, pagination.page(), pagination.taille(), tries.size());
    }

    @Override
    public List<ArretEnVigueurVue> enVigueur(LocataireId locataire, Instant moment) {
        return avis.values().stream().filter(candidat -> candidat.estEnVigueurPour(locataire, moment))
                .sorted(Comparator.comparing((AvisArret candidat) -> candidat.contenu().periode().debut())
                        .thenComparing(candidat -> candidat.id().valeur()))
                .map(candidat -> new ArretEnVigueurVue(candidat.id().valeur(), candidat.contenu().periode().debut(),
                        candidat.contenu().periode().fin(), candidat.contenu().message().francais(), candidat.contenu().message().anglais()))
                .toList();
    }

    private static AvisArretVue vue(AvisArret avis) {
        ContenuAvis contenu = avis.contenu();
        return new AvisArretVue(avis.id().valeur(), new AvisArretVue.Periode(contenu.periode().debut(), contenu.periode().fin()),
                new AvisArretVue.Message(contenu.message().francais(), contenu.message().anglais()),
                new AvisArretVue.Cible(contenu.cible().estTousLesLocataires(), contenu.cible().locataires().stream()
                        .map(LocataireId::valeur).sorted().toList()), avis.publieLe(), avis.retireLe());
    }

    private static AvisArret copie(AvisArret avis) {
        return AvisArret.reconstituer(avis.id(), avis.contenu(), avis.publieLe(), avis.retireLe());
    }
}

package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;

import java.time.Instant;
import java.util.List;

/** Bandeau d'arrêt du tenant (ST-41, règle 5), lu dans la portée du tenant : la RLS ne lui montre que les avis qui le visent. */
public interface ArretsEnVigueurLecture {

    /**
     * Avis publiés au plus tard à ce moment, non retirés, dont l'arrêt n'est pas terminé et qui visent ce tenant ; par début croissant,
     * au plus {@link ReferentielBorne#MAXIMUM}.
     */
    @ReferentielBorne
    List<ArretEnVigueurVue> enVigueur(LocataireId locataire, Instant moment);
}

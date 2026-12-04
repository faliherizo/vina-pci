package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.AvisArretDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.AvisArretMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Bandeau du tenant (ST-41, règle 5) lu dans la portée du tenant, jamais en portée plateforme : la RLS de
 * {@code plateforme.avis_arret} et de sa cible ne lui montre que les avis qui le visent.
 */
@Repository
public class ArretsEnVigueurAdaptateur implements ArretsEnVigueurLecture {

    private final AvisArretDepot depot;
    private final PorteeLocataire portee;

    public ArretsEnVigueurAdaptateur(AvisArretDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    @ReferentielBorne
    public List<ArretEnVigueurVue> enVigueur(LocataireId locataire, Instant moment) {
        portee.appliquer(locataire);
        return depot.enVigueur(locataire.valeur(), moment, PageRequest.of(0, ReferentielBorne.MAXIMUM)).stream()
                .map(AvisArretMappeur::enVigueur).toList();
    }
}

package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.LocataireJpa;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.ListeModulesMappeur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.LocataireMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

/** Registre des tenants pour la console de l'éditeur, en portée plateforme (ADR 0011), trié par code. */
@Repository
public class LocataireLectureAdaptateur implements LocataireLecture, EtatsLocatairesLecture {

    private static final Sort PAR_CODE = Sort.by("code");

    private final LocataireDepot depot;
    private final PorteePlateforme portee;

    public LocataireLectureAdaptateur(LocataireDepot depot, PorteePlateforme portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LocataireVue> lister(Pagination pagination, CriteresRegistre criteres) {
        portee.appliquer();
        org.springframework.data.domain.Page<LocataireJpa> page = depot.filtrer(criteres.recherche().map(LocataireLectureAdaptateur::motif)
                .orElse("%"), criteres.statut().map(Enum::name).orElse(LocataireDepot.TOUS), requete(pagination));
        return new Page<>(page.map(LocataireMappeur::vue).getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    /** Motif {@code LIKE} du texte cherché : minuscules, caractères spéciaux pris littéralement (ST-65, CA-2). */
    static String motif(String recherche) {
        String litteral = recherche.toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + litteral + "%";
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EtatLocataireVue> etats(Pagination pagination) {
        portee.appliquer();
        org.springframework.data.domain.Page<LocataireJpa> page = depot.findAll(requete(pagination));
        return new Page<>(page.map(LocataireLectureAdaptateur::etat).getContent(), pagination.page(), pagination.taille(),
                page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocataireVue> parIdentifiant(LocataireId id) {
        portee.appliquer();
        return depot.findById(id.valeur()).map(LocataireMappeur::vue);
    }

    private static EtatLocataireVue etat(LocataireJpa ligne) {
        return new EtatLocataireVue(ligne.locataireId(), ligne.code(), ligne.nom(), ligne.motifSuspension() == null,
                ListeModulesMappeur.codes(ligne.modulesInactifs()));
    }

    private static PageRequest requete(Pagination pagination) {
        return PageRequest.of(pagination.page() - 1, pagination.taille(), PAR_CODE);
    }
}

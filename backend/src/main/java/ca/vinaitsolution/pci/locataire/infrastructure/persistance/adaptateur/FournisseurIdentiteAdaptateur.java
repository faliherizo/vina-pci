package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.FournisseursIdentite;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.vue.FournisseurIdentiteVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.locataire.application.port.FournisseurIdentiteLecture;
import ca.vinaitsolution.pci.locataire.application.port.OrganisationLecture;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationListeeVue;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.application.vue.ReglageFournisseurVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.FournisseurIdentite;
import ca.vinaitsolution.pci.locataire.domaine.exception.EmetteurDejaUtilise;
import ca.vinaitsolution.pci.locataire.domaine.exception.LocataireIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.FournisseurIdentiteRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.enregistrement.FournisseurIdentiteEnregistrement;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.LocataireJpa;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.FournisseurIdentiteMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;

/**
 * Fournisseur d'identité dans la colonne {@code fournisseur_identite} du registre des tenants, en portée plateforme (ADR 0011) :
 * l'émetteur d'un jeton désigne le tenant avant que celui-ci soit connu (ADR 0036). Aucune autre donnée de tenant n'est lue.
 */
@Repository
public class FournisseurIdentiteAdaptateur implements FournisseurIdentiteRepository, FournisseurIdentiteLecture, FournisseursIdentite,
        OrganisationLecture {

    private final LocataireDepot depot;
    private final PorteePlateforme portee;
    private final JsonMapper json;
    private final Horloge horloge;

    public FournisseurIdentiteAdaptateur(LocataireDepot depot, PorteePlateforme portee, JsonMapper json, Horloge horloge) {
        this.depot = depot;
        this.portee = portee;
        this.json = json;
        this.horloge = horloge;
    }

    @Override
    @Transactional
    public void enregistrer(FournisseurIdentite fournisseur) {
        portee.appliquer();
        LocataireJpa ligne = depot.findById(fournisseur.locataire().valeur()).orElseThrow(LocataireIntrouvable::new);
        ligne.designerFournisseur(json.writeValueAsString(FournisseurIdentiteMappeur.document(fournisseur)), horloge.maintenant());
        try {
            depot.saveAndFlush(ligne);
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, EmetteurDejaUtilise::new);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FournisseurIdentite> charger(LocataireId locataire) {
        portee.appliquer();
        return parIdentifiant(locataire).map(document -> FournisseurIdentiteMappeur.domaine(locataire, document));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReglageFournisseurVue> duLocataire(LocataireId locataire) {
        portee.appliquer();
        return parIdentifiant(locataire).map(document -> new ReglageFournisseurVue(
                FournisseurIdentiteMappeur.vue(locataire, document), document.estActif(), document.estVisibleAuChoix()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FournisseurIdentiteVue> actifDuLocataire(LocataireId locataire) {
        portee.appliquer();
        return parIdentifiant(locataire).filter(FournisseurIdentiteEnregistrement::estActif)
                .map(document -> FournisseurIdentiteMappeur.vue(locataire, document));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FournisseurIdentiteVue> actifParEmetteur(String emetteur) {
        portee.appliquer();
        return depot.findByEmetteurAndFournisseurActifTrue(emetteur).map(ligne -> FournisseurIdentiteMappeur.vue(new LocataireId(ligne.locataireId()),
                document(ligne.fournisseurIdentite())));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrganisationVue> parCode(CodeLocataire code) {
        portee.appliquer();
        return depot.findByCodeAndMotifSuspensionIsNullAndFournisseurActifTrue(code.valeur()).map(ligne -> FournisseurIdentiteMappeur.organisation(ligne.code(), ligne.nom(),
                document(ligne.fournisseurIdentite())));
    }

    @Override
    @Transactional(readOnly = true)
    @ReferentielBorne
    public List<OrganisationListeeVue> visibles() {
        portee.appliquer();
        return depot.findByMotifSuspensionIsNullAndFournisseurActifTrueAndVisibleAuChoixTrueOrderByNomAscCodeAsc(
                Limit.of(ReferentielBorne.MAXIMUM)).stream()
                .map(ligne -> new OrganisationListeeVue(ligne.code(), ligne.nom())).toList();
    }

    private Optional<FournisseurIdentiteEnregistrement> parIdentifiant(LocataireId locataire) {
        return depot.findById(locataire.valeur()).map(LocataireJpa::fournisseurIdentite).map(this::document);
    }

    private FournisseurIdentiteEnregistrement document(String texte) {
        return json.readValue(texte, FournisseurIdentiteEnregistrement.class);
    }
}

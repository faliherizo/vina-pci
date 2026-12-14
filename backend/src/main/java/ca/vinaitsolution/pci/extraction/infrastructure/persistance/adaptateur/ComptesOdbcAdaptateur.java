package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.VerificateurScram;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot.CompteOdbcDepot;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CompteOdbcJpa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

/**
 * Comptes ODBC par les procédures de gestion de la base (ST-74, ADR 0064), appelées en procédures stockées JPA (aucun SQL natif) dans
 * la portée du tenant : la base en tire le tenant, jamais d'un paramètre. Le mot de passe n'y arrive qu'en vérificateur SCRAM.
 */
@Repository
public class ComptesOdbcAdaptateur implements ComptesOdbc, ComptesOdbcLecture {

    static final int OCTETS_SEL = 16;

    private final EntityManager entites;
    private final CompteOdbcDepot depot;
    private final PorteeLocataire portee;
    private final VerificateurScram scram;
    private final SecureRandom aleatoire = new SecureRandom();

    public ComptesOdbcAdaptateur(EntityManager entites, CompteOdbcDepot depot, PorteeLocataire portee, VerificateurScram scram) {
        this.entites = entites;
        this.depot = depot;
        this.portee = portee;
        this.scram = scram;
    }

    @Override
    @Transactional
    public void creer(LocataireId locataire, CompteOdbc compte, MotDePasseOdbc motDePasse) {
        portee.appliquer(locataire);
        StoredProcedureQuery appel = procedure("rapports_interne.creer_compte", 4);
        appel.setParameter(1, compte.nom().valeur()).setParameter(2, compte.libelle().valeur()).setParameter(3, compte.creePar().sujet())
                .setParameter(4, verificateur(motDePasse));
        appel.execute();
    }

    @Override
    @Transactional
    public void renouveler(LocataireId locataire, NomCompteOdbc nom, MotDePasseOdbc motDePasse) {
        portee.appliquer(locataire);
        StoredProcedureQuery appel = procedure("rapports_interne.renouveler_compte", 2);
        appel.setParameter(1, nom.valeur()).setParameter(2, verificateur(motDePasse));
        appel.execute();
    }

    @Override
    @Transactional
    public void revoquer(LocataireId locataire, NomCompteOdbc nom) {
        portee.appliquer(locataire);
        StoredProcedureQuery appel = procedure("rapports_interne.revoquer_compte", 1);
        appel.setParameter(1, nom.valeur());
        appel.execute();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteOdbcVue> actifs(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.actifs(locataire.valeur(), PageRequest.ofSize(ReferentielBorne.MAXIMUM)).stream().map(ComptesOdbcAdaptateur::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CompteOdbcVue> actif(LocataireId locataire, NomCompteOdbc nom) {
        portee.appliquer(locataire);
        return depot.actif(locataire.valeur(), nom.valeur()).map(ComptesOdbcAdaptateur::vue);
    }

    private StoredProcedureQuery procedure(String nom, int parametres) {
        StoredProcedureQuery appel = entites.createStoredProcedureQuery(nom);
        for (int rang = 1; rang <= parametres; rang++) {
            appel.registerStoredProcedureParameter(rang, String.class, ParameterMode.IN);
        }
        return appel;
    }

    private String verificateur(MotDePasseOdbc motDePasse) {
        byte[] sel = new byte[OCTETS_SEL];
        aleatoire.nextBytes(sel);
        return scram.calculer(motDePasse.valeur(), sel);
    }

    private static CompteOdbcVue vue(CompteOdbcJpa compte) {
        return new CompteOdbcVue(compte.nomRole(), compte.libelle(), compte.creePar(), compte.creeLe(),
                Optional.ofNullable(compte.renouveleLe()));
    }
}

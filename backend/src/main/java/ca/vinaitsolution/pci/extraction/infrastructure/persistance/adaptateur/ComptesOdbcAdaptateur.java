package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.TransactionDuTenant;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseMotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot.CompteOdbcDepot;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CompteOdbcJpa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Comptes ODBC par les procédures de gestion de la base (ST-74, ADR 0064), appelées en procédures stockées JPA (aucun SQL natif) dans
 * la portée du tenant : la base en tire le tenant, jamais d'un paramètre. Le mot de passe y est remis sous la forme propre au moteur
 * ({@link RemiseMotDePasseOdbc}). Chaque geste est une {@link TransactionDuTenant} : rejouée si SQL Server la désigne victime d'un
 * interblocage sur le cache de sécurité (ST-77).
 */
@Repository
public class ComptesOdbcAdaptateur implements ComptesOdbc, ComptesOdbcLecture {

    private final EntityManager entites;
    private final CompteOdbcDepot depot;
    private final TransactionDuTenant transaction;
    private final RemiseMotDePasseOdbc remise;

    public ComptesOdbcAdaptateur(EntityManager entites, CompteOdbcDepot depot, TransactionDuTenant transaction,
                                 RemiseMotDePasseOdbc remise) {
        this.entites = entites;
        this.depot = depot;
        this.transaction = transaction;
        this.remise = remise;
    }

    @Override
    public void creer(LocataireId locataire, CompteOdbc compte, MotDePasseOdbc motDePasse) {
        transaction.executer(locataire, () -> procedure("rapports_interne.creer_compte", 4).setParameter(1, compte.nom().valeur())
                .setParameter(2, compte.libelle().valeur()).setParameter(3, compte.creePar().sujet())
                .setParameter(4, remise.remettre(motDePasse)).execute());
    }

    @Override
    public void renouveler(LocataireId locataire, NomCompteOdbc nom, MotDePasseOdbc motDePasse) {
        transaction.executer(locataire, () -> procedure("rapports_interne.renouveler_compte", 2).setParameter(1, nom.valeur())
                .setParameter(2, remise.remettre(motDePasse)).execute());
    }

    @Override
    public void revoquer(LocataireId locataire, NomCompteOdbc nom) {
        transaction.executer(locataire, () -> procedure("rapports_interne.revoquer_compte", 1).setParameter(1, nom.valeur()).execute());
    }

    @Override
    public List<CompteOdbcVue> actifs(LocataireId locataire) {
        return transaction.obtenir(locataire, () -> depot.actifs(locataire.valeur(), PageRequest.ofSize(ReferentielBorne.MAXIMUM)).stream()
                .map(ComptesOdbcAdaptateur::vue).toList());
    }

    @Override
    public Optional<CompteOdbcVue> actif(LocataireId locataire, NomCompteOdbc nom) {
        return transaction.obtenir(locataire, () -> depot.actif(locataire.valeur(), nom.valeur()).map(ComptesOdbcAdaptateur::vue));
    }

    private StoredProcedureQuery procedure(String nom, int parametres) {
        StoredProcedureQuery appel = entites.createStoredProcedureQuery(nom);
        for (int rang = 1; rang <= parametres; rang++) {
            appel.registerStoredProcedureParameter(rang, String.class, ParameterMode.IN);
        }
        return appel;
    }

    private static CompteOdbcVue vue(CompteOdbcJpa compte) {
        return new CompteOdbcVue(compte.nomRole(), compte.libelle(), compte.creePar(), compte.creeLe(),
                Optional.ofNullable(compte.renouveleLe()), compte.mode());
    }
}

package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Comptes ODBC en mémoire (ST-74) : même contrat que les fonctions de gestion de la base ; garde le dernier mot de passe reçu. Rattache
 * aussi les identités Entra (ST-77) comme le fait Azure SQL : une identité n'a qu'un compte dans la base, tous tenants confondus.
 */
public class ComptesOdbcMemoire implements ComptesOdbc, ComptesOdbcLecture, IdentitesEntraOdbc {

    public static final Instant CREE = Instant.parse("2026-12-14T09:00:00Z");
    public static final Instant RENOUVELE = Instant.parse("2026-12-15T09:00:00Z");

    private final List<Ligne> lignes = new ArrayList<>();
    private final Map<String, MotDePasseOdbc> motsDePasse = new HashMap<>();

    @Override
    public void creer(LocataireId locataire, CompteOdbc compte, MotDePasseOdbc motDePasse) {
        ajouter(locataire, compte, ModeCompteOdbc.MOT_DE_PASSE);
        motsDePasse.put(compte.nom().valeur(), motDePasse);
    }

    @Override
    public void rattacher(LocataireId locataire, CompteOdbc compte) {
        if (lignes.stream().anyMatch(ligne -> ligne.compte().nom().equals(compte.nom().valeur()))) {
            throw new IdentiteEntraDejaRattachee();
        }
        ajouter(locataire, compte, ModeCompteOdbc.ENTRA);
    }

    private void ajouter(LocataireId locataire, CompteOdbc compte, ModeCompteOdbc mode) {
        lignes.add(new Ligne(locataire, new CompteOdbcVue(compte.nom().valeur(), compte.libelle().valeur(), compte.creePar().sujet(),
                CREE.plusSeconds(lignes.size()), Optional.empty(), mode)));
    }

    @Override
    public void renouveler(LocataireId locataire, NomCompteOdbc nom, MotDePasseOdbc motDePasse) {
        lignes.replaceAll(ligne -> ligne.estLe(locataire, nom) ? ligne.renouvelee() : ligne);
        motsDePasse.put(nom.valeur(), motDePasse);
    }

    @Override
    public void revoquer(LocataireId locataire, NomCompteOdbc nom) {
        lignes.removeIf(ligne -> ligne.estLe(locataire, nom));
        motsDePasse.remove(nom.valeur());
    }

    @Override
    public List<CompteOdbcVue> actifs(LocataireId locataire) {
        return lignes.stream().filter(ligne -> ligne.locataire().equals(locataire)).map(Ligne::compte).toList();
    }

    @Override
    public Optional<CompteOdbcVue> actif(LocataireId locataire, NomCompteOdbc nom) {
        return lignes.stream().filter(ligne -> ligne.estLe(locataire, nom)).map(Ligne::compte).findFirst();
    }

    public Optional<MotDePasseOdbc> motDePasse(String nom) {
        return Optional.ofNullable(motsDePasse.get(nom));
    }

    private record Ligne(LocataireId locataire, CompteOdbcVue compte) {

        boolean estLe(LocataireId autre, NomCompteOdbc nom) {
            return locataire.equals(autre) && compte.nom().equals(nom.valeur());
        }

        Ligne renouvelee() {
            return new Ligne(locataire, new CompteOdbcVue(compte.nom(), compte.libelle(), compte.creePar(), compte.creeLe(),
                    Optional.of(RENOUVELE), compte.mode()));
        }
    }
}

package ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.FuseauHoraire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.LanguesActives;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MotifSuspension;
import ca.vinaitsolution.pci.locataire.domaine.valeur.NomLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ProfilLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.SujetAdministrateur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.LocataireJpa;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Ligne du registre ↔ tenant du domaine et vue de la console ; langues actives séparées par des virgules. */
public final class LocataireMappeur {

    static final String SEPARATEUR = ",";

    private LocataireMappeur() {
    }

    public static LocataireJpa jpa(Locataire locataire, Instant inscritLe) {
        ProfilLocataire profil = locataire.profil();
        return new LocataireJpa(locataire.id().valeur(), new LocataireJpa.Profil(profil.code().valeur(), profil.nom().valeur(),
                String.join(SEPARATEUR, profil.langues().valeurs()), profil.fuseau().valeur(), locataire.administrateurInitial().valeur()),
                locataire.suspension().map(MotifSuspension::texte).orElse(null), inscritLe);
    }

    public static Locataire locataire(LocataireJpa ligne) {
        LocataireJpa.Profil profil = ligne.profil();
        return new Locataire(new LocataireId(ligne.locataireId()),
                new ProfilLocataire(new CodeLocataire(profil.code()), new NomLocataire(profil.nom()),
                        new LanguesActives(langues(profil)), new FuseauHoraire(profil.fuseau())),
                new SujetAdministrateur(profil.administrateur()), Optional.ofNullable(ligne.motifSuspension()).map(MotifSuspension::new));
    }

    public static LocataireVue vue(LocataireJpa ligne) {
        LocataireJpa.Profil profil = ligne.profil();
        return new LocataireVue(ligne.locataireId(), profil.code(), profil.nom(), langues(profil), profil.fuseau(), profil.administrateur(),
                Optional.ofNullable(ligne.motifSuspension()));
    }

    private static List<String> langues(LocataireJpa.Profil profil) {
        return List.of(profil.langues().split(SEPARATEUR));
    }
}

package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.identite.application.commande.InscrireUtilisateurCommande;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.IdentiteUtilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomAffiche;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.util.Optional;

/** Inscrit un utilisateur actif, sans aucun rôle (MT-07) ; l'unicité du sujet est garantie par la base. */
public class InscrireUtilisateurGestionnaire {

    private final UtilisateurRepository utilisateurs;
    private final GenerateurIdentifiant generateur;

    public InscrireUtilisateurGestionnaire(UtilisateurRepository utilisateurs, GenerateurIdentifiant generateur) {
        this.utilisateurs = utilisateurs;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "identite.utilisateur.inscrire")
    public UtilisateurId traiter(InscrireUtilisateurCommande commande) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<SujetUtilisateur> sujet = erreurs.champ(() -> new SujetUtilisateur(commande.sujet()));
        Optional<NomAffiche> nom = erreurs.champ(() -> new NomAffiche(commande.nomAffiche()));
        erreurs.verifier();
        Utilisateur utilisateur = Utilisateur.inscrire(new UtilisateurId(generateur.nouveau()), commande.locataire(),
                new IdentiteUtilisateur(sujet.orElseThrow(), nom.orElseThrow()));
        utilisateurs.ajouter(utilisateur);
        return utilisateur.id();
    }
}

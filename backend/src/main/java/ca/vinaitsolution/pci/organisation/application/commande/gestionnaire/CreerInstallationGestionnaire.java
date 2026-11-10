package ca.vinaitsolution.pci.organisation.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.organisation.application.commande.CreerInstallationCommande;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CodeStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.NomStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PeriodeActivite;

import java.util.Optional;

/** Crée une installation (MT-03, CA-1) ; l'unicité du code est garantie par la base. */
public class CreerInstallationGestionnaire {

    private final InstallationRepository installations;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public CreerInstallationGestionnaire(InstallationRepository installations, GenerateurIdentifiant generateur,
                                         Horloge horloge) {
        this.installations = installations;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public InstallationId traiter(CreerInstallationCommande commande) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<CodeStructure> code = erreurs.champ(() -> new CodeStructure(commande.code()));
        Optional<NomStructure> nom = erreurs.champ(() -> new NomStructure(commande.nom()));
        erreurs.verifier();
        Installation installation = new Installation(new InstallationId(generateur.nouveau()), commande.locataire(),
                new Description(code.orElseThrow(), nom.orElseThrow()),
                PeriodeActivite.ouverteLe(commande.activeDu().orElseGet(horloge::aujourdhui)));
        installations.ajouter(installation);
        return installation.id();
    }
}

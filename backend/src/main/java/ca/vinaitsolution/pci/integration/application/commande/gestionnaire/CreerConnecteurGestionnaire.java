package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.CreerConnecteurCommande;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.CodeConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ConnecteurId;
import ca.vinaitsolution.pci.integration.domaine.valeur.DefinitionConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.NomConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ParametresConnecteur;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;

import java.util.Optional;
import java.util.UUID;

/**
 * Crée un connecteur actif (ST-01, règle 6) : l'installation émettrice est une installation active du tenant et les types
 * d'identifiant sont des types actifs du tenant (ST-13) ; toutes les erreurs sont rapportées en une fois.
 */
public class CreerConnecteurGestionnaire {

    static final String INSTALLATION_INCONNUE = "integration.connecteur.installation-inconnue";
    static final String TYPE_INCONNU = "integration.connecteur.type-inconnu";

    private final ConnecteurRepository connecteurs;
    private final RepertoireInstallations installations;
    private final TypeIdentifiantLecture types;
    private final GenerateurIdentifiant generateur;

    public CreerConnecteurGestionnaire(ConnecteurRepository connecteurs, RepertoireInstallations installations,
                                       TypeIdentifiantLecture types, GenerateurIdentifiant generateur) {
        this.connecteurs = connecteurs;
        this.installations = installations;
        this.types = types;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "integration.connecteur.creer")
    public ConnecteurId traiter(CreerConnecteurCommande commande) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<CodeConnecteur> code = erreurs.champ(() -> new CodeConnecteur(commande.code()));
        Optional<NomConnecteur> nom = erreurs.champ(() -> new NomConnecteur(commande.nom()));
        Optional<ParametresConnecteur> parametres = parametres(commande, erreurs);
        erreurs.verifier();
        Connecteur connecteur = new Connecteur(new ConnecteurId(generateur.nouveau()), commande.locataire(),
                new Connecteur.Etat(new DefinitionConnecteur(code.orElseThrow(), nom.orElseThrow()), parametres.orElseThrow(),
                        true));
        connecteurs.ajouter(connecteur);
        return connecteur.id();
    }

    private Optional<ParametresConnecteur> parametres(CreerConnecteurCommande commande, ErreursValidation erreurs) {
        CreerConnecteurCommande.Configuration configuration = commande.configuration();
        Optional<UUID> installation = configuration.installation().filter(id -> installations
                .installation(commande.locataire(), id.toString()).filter(InstallationVue::estActive).isPresent());
        if (installation.isEmpty()) {
            erreurs.ajouter("installationId", INSTALLATION_INCONNUE);
            return Optional.empty();
        }
        Optional<ParametresConnecteur> parametres = erreurs.champ(() -> new ParametresConnecteur(configuration.systemeSource(),
                installation.get(), configuration.typeDossier(), configuration.typeProvincial(), configuration.estInstallationParMessage()));
        parametres.ifPresent(retenus -> verifierTypes(commande.locataire(), retenus, erreurs));
        return parametres;
    }

    private void verifierTypes(LocataireId locataire, ParametresConnecteur parametres, ErreursValidation erreurs) {
        if (!estActif(locataire, parametres.typeDossier())) {
            erreurs.ajouter("typeDossier", TYPE_INCONNU);
        }
        if (parametres.typeProvincial().filter(type -> !estActif(locataire, type)).isPresent()) {
            erreurs.ajouter("typeProvincial", TYPE_INCONNU);
        }
    }

    private boolean estActif(LocataireId locataire, String code) {
        return types.parCode(locataire, code).filter(TypeIdentifiantVue::estActif).isPresent();
    }
}

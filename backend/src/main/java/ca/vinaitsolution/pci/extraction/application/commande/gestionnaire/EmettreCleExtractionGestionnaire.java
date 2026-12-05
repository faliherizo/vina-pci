package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.extraction.application.commande.EmettreCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.vue.CleEmiseVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondClesExtractionAtteint;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.DureeValidite;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.JetonCleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;

import java.time.Instant;

/**
 * Émet une clé d'extraction pour la personne connectée (ST-45, ADR 0049) : le secret est tiré au hasard, seule son empreinte est
 * conservée, et la clé complète n'est rendue qu'une fois ;
 * au plus {@value CleExtraction#ACTIVES_MAXIMALES} clés actives par personne.
 */
public class EmettreCleExtractionGestionnaire {

    private final CleExtractionRepository cles;
    private final GenerateurSecret secrets;
    private final GenerateurIdentifiant identifiants;
    private final Horloge horloge;

    public EmettreCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets, GenerateurIdentifiant identifiants,
                                            Horloge horloge) {
        this.cles = cles;
        this.secrets = secrets;
        this.identifiants = identifiants;
        this.horloge = horloge;
    }

    public CleEmiseVue traiter(EmettreCleExtractionCommande commande) {
        LibelleCle libelle = new LibelleCle(commande.libelle().orElse(null));
        DureeValidite duree = commande.joursValidite().map(DureeValidite::new).orElseGet(DureeValidite::parDefaut);
        Instant maintenant = horloge.maintenant();
        if (cles.activesDe(commande.locataire(), commande.auteur(), maintenant) >= CleExtraction.ACTIVES_MAXIMALES) {
            throw new PlafondClesExtractionAtteint();
        }
        CleExtractionId id = new CleExtractionId(identifiants.nouveau());
        SecretCle secret = secrets.nouveau();
        Emission emission = new Emission(commande.locataire(), commande.auteur(), libelle, maintenant, duree.echeance(maintenant));
        cles.ajouter(CleExtraction.emettre(id, emission, secrets.empreinte(secret)));
        return new CleEmiseVue(id.valeur(), new JetonCleExtraction(commande.locataire(), id, secret).texte(), emission.expireLe());
    }
}

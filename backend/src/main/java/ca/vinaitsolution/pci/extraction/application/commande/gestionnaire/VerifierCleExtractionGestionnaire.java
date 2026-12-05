package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;
import ca.vinaitsolution.pci.extraction.application.commande.VerifierCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.JetonCleExtraction;

import java.time.Instant;
import java.util.Optional;

/**
 * Vérifie une clé présentée (ST-45) : forme, existence dans son tenant, secret, échéance et révocation. Une clé admise consigne sa
 * dernière utilisation, que la personne voit dans sa liste. Un refus ne dit pas pourquoi.
 */
public class VerifierCleExtractionGestionnaire {

    private final CleExtractionRepository cles;
    private final GenerateurSecret secrets;
    private final Horloge horloge;

    public VerifierCleExtractionGestionnaire(CleExtractionRepository cles, GenerateurSecret secrets, Horloge horloge) {
        this.cles = cles;
        this.secrets = secrets;
        this.horloge = horloge;
    }

    public Optional<CleExtractionVerifieeVue> traiter(VerifierCleExtractionCommande commande) {
        Instant maintenant = horloge.maintenant();
        return JetonCleExtraction.lire(commande.cle()).flatMap(jeton -> cles.charger(jeton.locataire(), jeton.cle())
                        .filter(cle -> cle.admet(secrets.empreinte(jeton.secret()), maintenant)))
                .map(cle -> admettre(cle, maintenant));
    }

    private CleExtractionVerifieeVue admettre(CleExtraction cle, Instant maintenant) {
        cle.consignerUtilisation(maintenant);
        cles.mettreAJour(cle);
        return new CleExtractionVerifieeVue(cle.emission().locataire(), cle.emission().proprietaire().sujet(), cle.id().valeur(),
                cle.emission().emiseLe(), cle.emission().expireLe());
    }
}

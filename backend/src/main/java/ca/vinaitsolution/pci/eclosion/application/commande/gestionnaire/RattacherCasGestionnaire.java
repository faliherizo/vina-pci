package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.eclosion.application.commande.RattacherCasCommande;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieRattachementVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Rattache un cas à une éclosion (ST-06, règle 2, CA-2) : justification obligatoire, cas du tenant visible dans la portée de
 * gestion (404 sinon), auteur et moment tracés.
 */
public class RattacherCasGestionnaire {

    static final String CAS_REQUIS = "eclosion.cas-requis";
    static final String JUSTIFICATION_REQUISE = "eclosion.justification-requise";
    static final String JUSTIFICATION_TROP_LONGUE = "eclosion.justification-trop-longue";

    private final EclosionRepository eclosions;
    private final ContexteEclosionGestionnaire contexte;
    private final ObservationCas observation;
    private final Horloge horloge;

    public RattacherCasGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte, ObservationCas observation,
                                    Horloge horloge) {
        this.eclosions = eclosions;
        this.contexte = contexte;
        this.observation = observation;
        this.horloge = horloge;
    }

    public void traiter(RattacherCasCommande commande) {
        Eclosion eclosion = contexte.gerable(commande.locataire(), commande.eclosion());
        SaisieRattachementVue saisie = commande.saisie();
        List<ErreurChamp> erreurs = Stream.of(erreurCas(saisie), erreurJustification(saisie)).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        UUID cas = saisie.cas().orElseThrow();
        observation.observes(commande.locataire(), Set.of(cas)).stream().filter(this::estVisible).findFirst()
                .orElseThrow(CasIntrouvable::new);
        eclosion.rattacher(new Rattachement(new CasRef(cas), saisie.justification().orElseThrow().strip(),
                new Signature(commande.auteur(), horloge.maintenant())));
        eclosions.mettreAJour(eclosion);
    }

    /** Cas d'une installation de la portée ; un cas hors séjour n'est visible qu'avec une portée sur tout le tenant. */
    private boolean estVisible(CasObserveVue cas) {
        String permission = PermissionEclosion.GERER.code();
        return cas.installationId().map(installation -> contexte.portee().autorise(permission, installation.toString()))
                .orElseGet(() -> contexte.portee().installationsAutorisees(permission).isEmpty());
    }

    private static Optional<ErreurChamp> erreurCas(SaisieRattachementVue saisie) {
        return saisie.cas().isPresent() ? Optional.empty() : Optional.of(new ErreurChamp("casId", CAS_REQUIS));
    }

    private static Optional<ErreurChamp> erreurJustification(SaisieRattachementVue saisie) {
        Optional<String> justification = saisie.justification().map(String::strip).filter(texte -> !texte.isEmpty());
        if (justification.isEmpty()) {
            return Optional.of(new ErreurChamp("justification", JUSTIFICATION_REQUISE));
        }
        return Rattachement.estJustifiee(justification.get()) ? Optional.empty()
                : Optional.of(new ErreurChamp("justification", JUSTIFICATION_TROP_LONGUE));
    }
}

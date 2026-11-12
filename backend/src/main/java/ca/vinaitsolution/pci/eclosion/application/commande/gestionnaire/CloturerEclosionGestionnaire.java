package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.eclosion.application.commande.CloturerEclosionCommande;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Clôture une éclosion (ST-06, règle 3, CA-3) : fin non future, ≥ début de l'éclosion et ≥ début du dernier cas rattaché, relu
 * dans surveillance au moment de clôturer (un cas déclaré peut avoir été corrigé).
 */
public class CloturerEclosionGestionnaire {

    static final String FIN_REQUISE = "eclosion.cloture.fin-requise";
    static final String FIN_FUTURE = "eclosion.cloture.fin-future";

    private final EclosionRepository eclosions;
    private final ContexteEclosionGestionnaire contexte;
    private final ObservationCas observation;
    private final Horloge horloge;

    public CloturerEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte,
                                        ObservationCas observation, Horloge horloge) {
        this.eclosions = eclosions;
        this.contexte = contexte;
        this.observation = observation;
        this.horloge = horloge;
    }

    public void traiter(CloturerEclosionCommande commande) {
        Eclosion eclosion = contexte.gerable(commande.locataire(), commande.eclosion());
        LocalDate fin = commande.fin().orElseThrow(() -> ValidationEchouee.surLeChamp("fin", FIN_REQUISE));
        if (fin.isAfter(horloge.aujourdhui())) {
            throw ValidationEchouee.surLeChamp("fin", FIN_FUTURE);
        }
        Optional<LocalDate> dernierCas = observation.observes(commande.locataire(), eclosion.cas().stream().map(CasRef::valeur)
                .collect(Collectors.toUnmodifiableSet())).stream().map(CasObserveVue::debut).max(LocalDate::compareTo);
        eclosion.cloturer(new Cloture(fin, new Signature(commande.auteur(), horloge.maintenant())), dernierCas);
        eclosions.mettreAJour(eclosion);
    }
}

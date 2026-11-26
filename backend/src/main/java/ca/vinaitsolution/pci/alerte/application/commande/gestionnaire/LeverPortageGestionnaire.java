package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.LeverPortageCommande;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Lève un portage du patient (ST-05, règle 6) : fin et motif de fin en vigueur exigés ; un portage levé l'est définitivement. La fin
 * est signalée (ST-28).
 */
public class LeverPortageGestionnaire {

    static final String FIN_REQUISE = "alerte.portage.fin-requise";
    static final String MOTIF_REQUIS = "alerte.portage.motif-requis";
    static final String MOTIF_INCONNU = "alerte.portage.motif-inconnu";

    private final PortageRepository portages;
    private final ParametresAlerteRepository parametres;
    private final ValeursAlerteGestionnaire valeurs;
    private final Services services;

    /** Horloge et publication du mouvement (ST-28). */
    public record Services(Horloge horloge, PublicateurEvenements publicateur) {
    }

    public LeverPortageGestionnaire(PortageRepository portages, ParametresAlerteRepository parametres,
                                    ValeursAlerteGestionnaire valeurs, Services services) {
        this.portages = portages;
        this.parametres = parametres;
        this.valeurs = valeurs;
        this.services = services;
    }

    public void traiter(LeverPortageCommande commande) {
        Portage portage = portages.charger(commande.locataire(), new PortageId(commande.cible().portage()))
                .filter(trouve -> trouve.declaration().patient().equals(new PatientRef(commande.cible().patient())))
                .orElseThrow(PortageIntrouvable::new);
        List<ErreurChamp> erreurs = Stream.of(
                commande.fin().isEmpty() ? Optional.of(new ErreurChamp("fin", FIN_REQUISE)) : Optional.<ErreurChamp>empty(),
                erreurMotif(commande)).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        portage.lever(new LeveePortage(commande.fin().orElseThrow(), new ValeurRef(commande.motif().orElseThrow()),
                new Signature(commande.auteur(), services.horloge().maintenant())));
        portages.mettreAJour(portage);
        services.publicateur().publier(portage.signal(services.horloge().maintenant()));
    }

    private Optional<ErreurChamp> erreurMotif(LeverPortageCommande commande) {
        if (commande.motif().isEmpty()) {
            return Optional.of(new ErreurChamp("motifFinId", MOTIF_REQUIS));
        }
        return valeurs.enVigueur(commande.locataire(), parametres.charger(commande.locataire()).designation().motifsFin())
                .contains(commande.motif().get()) ? Optional.empty() : Optional.of(new ErreurChamp("motifFinId", MOTIF_INCONNU));
    }
}

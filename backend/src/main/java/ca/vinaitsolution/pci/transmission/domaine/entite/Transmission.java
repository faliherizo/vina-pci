package ca.vinaitsolution.pci.transmission.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.exception.SaisieManuelleImpossible;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * Transmission de la boîte d'envoi (ST-07 a, règle 3) : distribuée au moins une fois, jamais perdue ; reprise espacée si la destination
 * est indisponible, revue chaque heure si elle n'est pas configurée, exception sur refus explicite. En mode manuel (ST-76), la déclaration
 * SI-SPIN attend d'être saisie à la main ; saisie, elle n'est jamais envoyée.
 */
public final class Transmission {

    public static final Duration REVUE_NON_CONFIGUREE = Duration.ofHours(1);
    public static final Duration ATTENTE_MAXIMALE = Duration.ofHours(24);
    private static final Set<StatutTransmission> SAISISSABLES = EnumSet.of(StatutTransmission.A_SAISIR, StatutTransmission.EXCEPTION);

    private final Identite identite;
    private Suivi suivi;

    /** Identifiant, tenant, destination, charge et moment de la préparation. */
    public record Identite(TransmissionId id, LocataireId locataire, DestinationTransmission destination, Charge charge,
                           Instant prepareeLe) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(destination, "destination");
            Objects.requireNonNull(charge, "charge");
            Objects.requireNonNull(prepareeLe, "prepareeLe");
        }
    }

    /**
     * Statut, tentatives comptées, prochain essai, motif du dernier écart, moment de la transmission ou de la saisie manuelle, et
     * personne qui l'a saisie (ST-76).
     */
    public record Suivi(StatutTransmission statut, int tentatives, Instant prochainEssai, Optional<String> motif, Optional<Instant> transmiseLe,
                        Optional<Acteur> saisiePar) {

        public Suivi {
            Objects.requireNonNull(statut, "statut");
            Objects.requireNonNull(prochainEssai, "prochainEssai");
            Objects.requireNonNull(motif, "motif");
            Objects.requireNonNull(transmiseLe, "transmiseLe");
            Objects.requireNonNull(saisiePar, "saisiePar");
        }
    }

    public Transmission(Identite identite, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.suivi = Objects.requireNonNull(suivi, "suivi");
    }

    public static Transmission preparer(Identite identite) {
        return new Transmission(identite, new Suivi(StatutTransmission.EN_ATTENTE, 0, identite.prepareeLe(), Optional.empty(), Optional.empty(),
                Optional.empty()));
    }

    public void transmise(Instant le) {
        suivi = new Suivi(StatutTransmission.TRANSMISE, suivi.tentatives() + 1, le, Optional.empty(), Optional.of(le), Optional.empty());
    }

    /** Destination indisponible : reprise après 2ⁿ minutes, au plus {@link #ATTENTE_MAXIMALE}. */
    public void indisponible(Instant le) {
        int tentatives = suivi.tentatives() + 1;
        Duration attente = Duration.ofMinutes(1L << Math.min(tentatives, 11));
        suivi = new Suivi(StatutTransmission.EN_ATTENTE, tentatives, le.plus(attente.compareTo(ATTENTE_MAXIMALE) > 0 ? ATTENTE_MAXIMALE : attente),
                Optional.of("destination-indisponible"), Optional.empty(), Optional.empty());
    }

    /** Destination non configurée (Q-07) : en attente, revue plus tard, sans tentative comptée. */
    public void nonConfiguree(Instant le) {
        suivi = new Suivi(StatutTransmission.EN_ATTENTE, suivi.tentatives(), le.plus(REVUE_NON_CONFIGUREE), Optional.of("destination-non-configuree"),
                Optional.empty(), Optional.empty());
    }

    /** Refus explicite de la destination : exception motivée, à reprendre par une personne. */
    public void refusee(String motif, Instant le) {
        suivi = new Suivi(StatutTransmission.EXCEPTION, suivi.tentatives() + 1, le, Optional.of(motif), Optional.empty(), Optional.empty());
    }

    /** Mode manuel (ST-76) : rien n'est envoyé ni lu ; la déclaration attend d'être saisie à la main dans SI-SPIN. */
    public void aSaisir(Instant le) {
        suivi = new Suivi(StatutTransmission.A_SAISIR, suivi.tentatives(), le, Optional.empty(), Optional.empty(), Optional.empty());
    }

    /**
     * Retour au mode automatique (ST-76, CA-5) : une déclaration encore à saisir redevient à envoyer dès maintenant.
     *
     * @throws IllegalStateException garde-fou de programmation, jamais atteint par une saisie : la distribution ne reprend que les
     *                               déclarations lues « à saisir »
     */
    public void reprendre(Instant le) {
        if (suivi.statut() != StatutTransmission.A_SAISIR) {
            throw new IllegalStateException("Seule une déclaration à saisir se reprend");
        }
        suivi = new Suivi(StatutTransmission.EN_ATTENTE, suivi.tentatives(), le, Optional.empty(), Optional.empty(), Optional.empty());
    }

    /**
     * Saisie à la main dans SI-SPIN (ST-76, CA-4) : auteur et moment conservés ; la déclaration ne sera jamais envoyée.
     *
     * @throws SaisieManuelleImpossible si elle n'est ni à saisir ni en exception, ou si elle ne va pas à SI-SPIN
     */
    public void saisieManuellement(Acteur par, Instant le) {
        Objects.requireNonNull(par, "par");
        if (identite.destination() != DestinationTransmission.SI_SPIN || !SAISISSABLES.contains(suivi.statut())) {
            throw new SaisieManuelleImpossible();
        }
        suivi = new Suivi(StatutTransmission.SAISIE_MANUELLE, suivi.tentatives(), le, Optional.empty(), Optional.of(le), Optional.of(par));
    }

    public Identite identite() {
        return identite;
    }

    public Suivi suivi() {
        return suivi;
    }
}

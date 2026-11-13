package ca.vinaitsolution.pci.transmission.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Transmission de la boîte d'envoi (ST-07 a, règle 3) : distribuée au moins une fois, jamais perdue ; reprise espacée si la destination
 * est indisponible, revue chaque heure si elle n'est pas configurée, exception sur refus explicite.
 */
public final class Transmission {

    public static final Duration REVUE_NON_CONFIGUREE = Duration.ofHours(1);
    public static final Duration ATTENTE_MAXIMALE = Duration.ofHours(24);

    private final Identite identite;
    private Suivi suivi;

    /** Identifiant, tenant, destination, charge et moment de la préparation. */
    public record Identite(TransmissionId id, LocataireId locataire, DestinationTransmission destination, ChargeTransmission charge,
                           Instant prepareeLe) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(destination, "destination");
            Objects.requireNonNull(charge, "charge");
            Objects.requireNonNull(prepareeLe, "prepareeLe");
        }
    }

    /** Statut, tentatives comptées, prochain essai, motif du dernier écart, moment de la transmission. */
    public record Suivi(StatutTransmission statut, int tentatives, Instant prochainEssai, Optional<String> motif, Optional<Instant> transmiseLe) {

        public Suivi {
            Objects.requireNonNull(statut, "statut");
            Objects.requireNonNull(prochainEssai, "prochainEssai");
            Objects.requireNonNull(motif, "motif");
            Objects.requireNonNull(transmiseLe, "transmiseLe");
        }
    }

    public Transmission(Identite identite, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.suivi = Objects.requireNonNull(suivi, "suivi");
    }

    public static Transmission preparer(Identite identite) {
        return new Transmission(identite, new Suivi(StatutTransmission.EN_ATTENTE, 0, identite.prepareeLe(), Optional.empty(), Optional.empty()));
    }

    public void transmise(Instant le) {
        suivi = new Suivi(StatutTransmission.TRANSMISE, suivi.tentatives() + 1, le, Optional.empty(), Optional.of(le));
    }

    /** Destination indisponible : reprise après 2ⁿ minutes, au plus {@link #ATTENTE_MAXIMALE}. */
    public void indisponible(Instant le) {
        int tentatives = suivi.tentatives() + 1;
        Duration attente = Duration.ofMinutes(1L << Math.min(tentatives, 11));
        suivi = new Suivi(StatutTransmission.EN_ATTENTE, tentatives, le.plus(attente.compareTo(ATTENTE_MAXIMALE) > 0 ? ATTENTE_MAXIMALE : attente),
                Optional.of("destination-indisponible"), Optional.empty());
    }

    /** Destination non configurée (Q-07) : en attente, revue plus tard, sans tentative comptée. */
    public void nonConfiguree(Instant le) {
        suivi = new Suivi(StatutTransmission.EN_ATTENTE, suivi.tentatives(), le.plus(REVUE_NON_CONFIGUREE), Optional.of("destination-non-configuree"),
                Optional.empty());
    }

    /** Refus explicite de la destination : exception motivée, à reprendre par une personne. */
    public void refusee(String motif, Instant le) {
        suivi = new Suivi(StatutTransmission.EXCEPTION, suivi.tentatives() + 1, le, Optional.of(motif), Optional.empty());
    }

    public Identite identite() {
        return identite;
    }

    public Suivi suivi() {
        return suivi;
    }
}

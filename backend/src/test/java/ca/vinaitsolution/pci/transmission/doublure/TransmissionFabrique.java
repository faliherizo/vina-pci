package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Charges, transmissions et horloge d'exemple. */
public final class TransmissionFabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-11-12T23:00:00Z");
    public static final UUID PROGRAMME = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
    public static final UUID PATIENT = UUID.fromString("00000000-0000-4000-8000-0000000000b1");
    public static final UUID ETAT = UUID.fromString("00000000-0000-4000-8000-0000000000e1");

    private TransmissionFabrique() {
    }

    public static ChargeTransmission charge(UUID etat, UUID programme) {
        return new ChargeTransmission(UUID.randomUUID(), Optional.of(PATIENT), programme, Optional.of(UUID.randomUUID()), LocalDate.of(2026, 11, 1),
                etat, MAINTENANT);
    }

    /** Charge préparée avant ST-07 c : sans patient. */
    public static ChargeTransmission chargeSansPatient(UUID etat, UUID programme) {
        return new ChargeTransmission(UUID.randomUUID(), Optional.empty(), programme, Optional.of(UUID.randomUUID()), LocalDate.of(2026, 11, 1),
                etat, MAINTENANT);
    }

    /** Mouvement de portage (ST-28) dans une installation connue, ou hors séjour. */
    public static ChargePortage portage(ChargePortage.Mouvement mouvement, Optional<UUID> installation) {
        return new ChargePortage(UUID.randomUUID(), PATIENT, UUID.randomUUID(), installation, mouvement, LocalDate.of(2026, 11, 10), MAINTENANT);
    }

    /** Transmission d'un mouvement de portage vers le système d'admission (ST-28). */
    public static Transmission portagePrepare(LocataireId locataire, Instant le) {
        return Transmission.preparer(new Transmission.Identite(new TransmissionId(UUID.randomUUID()), locataire, DestinationTransmission.ADMISSION,
                portage(ChargePortage.Mouvement.DEBUT, Optional.of(UUID.randomUUID())), le));
    }

    public static Transmission preparee(LocataireId locataire, Instant le) {
        return Transmission.preparer(new Transmission.Identite(new TransmissionId(UUID.randomUUID()), locataire, DestinationTransmission.SI_SPIN,
                charge(ETAT, PROGRAMME), le));
    }

    public static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.of(2026, 11, 12);
            }
        };
    }
}

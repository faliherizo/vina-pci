package ca.vinaitsolution.pci.identiteoidc.doublure;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Horloge de test que l'on avance à la main. */
public final class HorlogeReglable extends Clock {

    public static final Instant DEPART = Instant.parse("2026-12-07T15:00:00Z");

    private Instant maintenant;

    public HorlogeReglable() {
        this.maintenant = DEPART;
    }

    public void avancer(Duration duree) {
        maintenant = maintenant.plus(duree);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return maintenant;
    }
}

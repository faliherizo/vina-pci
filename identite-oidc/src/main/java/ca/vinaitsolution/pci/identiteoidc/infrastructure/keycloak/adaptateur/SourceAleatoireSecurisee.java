package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.port.SourceAleatoire;

import java.security.SecureRandom;
import java.util.Objects;

/** Aléatoire cryptographique du système : le sel et le nombre secret ne se prédisent pas. */
public final class SourceAleatoireSecurisee implements SourceAleatoire {

    private final SecureRandom generateur;

    public SourceAleatoireSecurisee() {
        this(new SecureRandom());
    }

    SourceAleatoireSecurisee(SecureRandom generateur) {
        this.generateur = Objects.requireNonNull(generateur, "generateur");
    }

    @Override
    public byte[] octets(int nombre) {
        byte[] octets = new byte[nombre];
        generateur.nextBytes(octets);
        return octets;
    }

    @Override
    public int entier(int borneExclue) {
        return generateur.nextInt(borneExclue);
    }
}

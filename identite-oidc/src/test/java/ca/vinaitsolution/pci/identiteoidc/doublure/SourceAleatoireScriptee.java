package ca.vinaitsolution.pci.identiteoidc.doublure;

import ca.vinaitsolution.pci.identiteoidc.domaine.port.SourceAleatoire;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/** Aléatoire déterministe : sels distincts à chaque tirage (compteur), nombres secrets rendus dans l'ordre donné. */
public final class SourceAleatoireScriptee implements SourceAleatoire {

    private final Deque<Integer> secrets = new ArrayDeque<>();
    private byte compteur;
    private int derniereBorneExclue;

    public SourceAleatoireScriptee(int... secrets) {
        Arrays.stream(secrets).forEach(this.secrets::add);
    }

    @Override
    public byte[] octets(int nombre) {
        compteur++;
        byte[] octets = new byte[nombre];
        Arrays.fill(octets, compteur);
        return octets;
    }

    @Override
    public int entier(int borneExclue) {
        derniereBorneExclue = borneExclue;
        return secrets.isEmpty() ? 0 : secrets.removeFirst();
    }

    public int derniereBorneExclue() {
        return derniereBorneExclue;
    }
}

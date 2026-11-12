package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;

/** Écriture d'un document Office en mémoire : l'échec d'entrée-sortie d'Apache POI devient une erreur non vérifiée (500). */
public final class EcritureOfficeAdaptateur {

    /** Ce qui écrit le document dans le flux. */
    @FunctionalInterface
    public interface Ecriture {
        void ecrire(OutputStream sortie) throws IOException;
    }

    private EcritureOfficeAdaptateur() {
    }

    public static byte[] octets(Ecriture ecriture) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        try {
            ecriture.ecrire(sortie);
        } catch (IOException echec) {
            throw new UncheckedIOException(echec);
        }
        return sortie.toByteArray();
    }
}

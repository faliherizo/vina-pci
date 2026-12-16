package ca.vinaitsolution.pci.commun.application.commande.gestionnaire;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gestionnaire d'essai du rejeu des interblocages (ADR 0068) : rangé dans un paquet {@code application.commande.gestionnaire} pour
 * être intercepté comme un vrai, il lève dans l'ordre les erreurs qu'on lui a confiées, puis rend sa commande.
 */
public class EssaiRejeuGestionnaire {

    private final AtomicInteger appels = new AtomicInteger();
    private final Deque<Throwable> erreurs = new ArrayDeque<>();

    public void echouerAvec(Throwable erreur) {
        erreurs.add(erreur);
    }

    public int appels() {
        return appels.get();
    }

    public String traiter(String commande) throws Throwable {
        appels.incrementAndGet();
        Throwable erreur = erreurs.poll();
        if (erreur != null) {
            throw erreur;
        }
        return commande;
    }
}

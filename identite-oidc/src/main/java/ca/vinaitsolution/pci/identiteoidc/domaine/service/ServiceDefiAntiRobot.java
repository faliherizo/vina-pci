package ca.vinaitsolution.pci.identiteoidc.domaine.service;

import ca.vinaitsolution.pci.identiteoidc.domaine.port.SourceAleatoire;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;

import java.time.Clock;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** Émet un défi anti-robot et juge la réponse du navigateur (principe d'ALTCHA, sans service tiers). */
public final class ServiceDefiAntiRobot {

    /** 128 bits de sel : deux défis n'ont pas le même. */
    public static final int OCTETS_DE_SEL = 16;

    /** Nombre décimal sans signe ; dix chiffres couvrent toute borne admise. */
    private static final Pattern NOMBRE = Pattern.compile("\\d{1,10}");

    private final ParametresDefi parametres;
    private final Clock horloge;
    private final SourceAleatoire aleatoire;
    private final FonctionEmpreinte empreinte;

    public ServiceDefiAntiRobot(ParametresDefi parametres, Clock horloge, SourceAleatoire aleatoire, FonctionEmpreinte empreinte) {
        this.parametres = Objects.requireNonNull(parametres, "parametres");
        this.horloge = Objects.requireNonNull(horloge, "horloge");
        this.aleatoire = Objects.requireNonNull(aleatoire, "aleatoire");
        this.empreinte = Objects.requireNonNull(empreinte, "empreinte");
    }

    /** Nouveau défi : sel aléatoire, nombre secret dans {@code [0, borne]}, échéance à l'horloge. */
    public DefiAntiRobot emettre() {
        String sel = HexFormat.of().formatHex(aleatoire.octets(OCTETS_DE_SEL));
        int secret = aleatoire.entier(parametres.borne() + 1);
        return new DefiAntiRobot(sel, empreinte.calculer(sel + secret), parametres.borne(),
            horloge.instant().plus(parametres.validite()));
    }

    /**
     * Juge une réponse. L'ordre importe : une réponse absente l'emporte (message utile au navigateur sans JavaScript), puis
     * l'absence de défi en attente (déjà consommé), puis l'échéance, puis l'exactitude.
     */
    public Verdict verifier(Optional<DefiAntiRobot> enAttente, String reponse) {
        if (reponse == null || reponse.isBlank()) {
            return Verdict.REPONSE_ABSENTE;
        }
        if (enAttente.isEmpty()) {
            return Verdict.DEFI_INCONNU;
        }
        DefiAntiRobot defi = enAttente.get();
        if (defi.estEchuA(horloge.instant())) {
            return Verdict.DEFI_ECHU;
        }
        return estSolution(defi, reponse.strip()) ? Verdict.ACCEPTE : Verdict.REPONSE_FAUSSE;
    }

    private boolean estSolution(DefiAntiRobot defi, String reponse) {
        if (!NOMBRE.matcher(reponse).matches()) {
            return false;
        }
        long nombre = Long.parseLong(reponse);
        if (nombre > defi.borne()) {
            return false;
        }
        return FonctionEmpreinte.egales(empreinte.calculer(defi.sel() + nombre), defi.empreinte());
    }
}

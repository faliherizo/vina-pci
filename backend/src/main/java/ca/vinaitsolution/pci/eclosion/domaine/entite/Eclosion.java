package ca.vinaitsolution.pci.eclosion.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasDejaRattache;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasTropNombreux;
import ca.vinaitsolution.pci.eclosion.domaine.exception.ClotureAnterieureDernierCas;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionCloturee;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Éclosion (ST-06, règle 1 ; EF-005, EF-021) : regroupe des cas rattachés avec justification, touche des lieux, prescrit des
 * mesures ; ouverte puis clôturée, elle ne se modifie plus une fois clôturée. Chaque modification incrémente sa version.
 */
public final class Eclosion {

    /** Borne de la fiche d'une éclosion (lecture bornée, API4). */
    public static final int MAXIMUM_CAS = 1000;

    static final String FIN_ANTERIEURE_DEBUT = "eclosion.cloture.fin-anterieure-debut";
    /** Erreur de programmation, jamais affichée : l'origine de l'ouverture ne correspond pas à la fabrique appelée (ST-50). */
    public static final String ORIGINE_INCOHERENTE = "eclosion.origine-incoherente";

    private final Identite identite;
    private final Ouverture ouverture;
    private Perimetre perimetre;
    private final List<Rattachement> rattachements;
    private Optional<Cloture> cloture;
    private int version;
    private final int versionLue;

    public record Identite(EclosionId id, LocataireId locataire) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
        }
    }

    /**
     * Ce qui est fixé à l'ouverture : numéro, catégorie, agent (s'il est connu), date de début, signature et, pour une éclosion
     * reprise d'un système source (ST-50), ce système ; vide pour une éclosion ouverte dans la plateforme.
     */
    public record Ouverture(NumeroEclosion numero, ValeurRef categorie, Optional<ValeurRef> agent, LocalDate debut,
                            Signature signature, Optional<SystemeSource> reprisDe) {

        public Ouverture {
            Objects.requireNonNull(numero, "numero");
            Objects.requireNonNull(categorie, "categorie");
            Objects.requireNonNull(agent, "agent");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(signature, "signature");
            Objects.requireNonNull(reprisDe, "reprisDe");
        }
    }

    /** Lieux touchés (au moins un) et mesures prescrites (règle 5). */
    public record Perimetre(Set<InstallationRef> lieux, Set<ValeurRef> mesures) {

        public Perimetre {
            lieux = Set.copyOf(Objects.requireNonNull(lieux, "lieux"));
            mesures = Set.copyOf(Objects.requireNonNull(mesures, "mesures"));
            if (lieux.isEmpty()) {
                throw new IllegalArgumentException("une éclosion touche au moins un lieu");
            }
        }
    }

    /** Rattachements dans l'ordre, clôture éventuelle et version. */
    public record Suivi(List<Rattachement> rattachements, Optional<Cloture> cloture, int version) {

        public static final Suivi INITIAL = new Suivi(List.of(), Optional.empty(), 0);

        public Suivi {
            rattachements = List.copyOf(Objects.requireNonNull(rattachements, "rattachements"));
            Objects.requireNonNull(cloture, "cloture");
        }
    }

    public Eclosion(Identite identite, Ouverture ouverture, Perimetre perimetre, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.ouverture = Objects.requireNonNull(ouverture, "ouverture");
        this.perimetre = Objects.requireNonNull(perimetre, "perimetre");
        Objects.requireNonNull(suivi, "suivi");
        this.rattachements = new ArrayList<>(suivi.rattachements());
        this.cloture = suivi.cloture();
        this.version = suivi.version();
        this.versionLue = suivi.version();
    }

    /** Ouvre une éclosion dans la plateforme ; une ouverture qui porte un système source relève de {@link #reprendre}. */
    public static Eclosion ouvrir(Identite identite, Ouverture ouverture, Perimetre perimetre) {
        if (ouverture.reprisDe().isPresent()) {
            throw new IllegalArgumentException(ORIGINE_INCOHERENTE);
        }
        return new Eclosion(identite, ouverture, perimetre, Suivi.INITIAL);
    }

    /**
     * Reprend une éclosion historique d'un système source (ST-50) : dans son état — clôturée à sa fin, ou ouverte —, en version 0 et
     * sans cas rattaché ; l'ouverture porte le système source. Une clôture ne précède pas le début (règle 3).
     */
    public static Eclosion reprendre(Identite identite, Ouverture ouverture, Perimetre perimetre, Optional<Cloture> cloture) {
        if (ouverture.reprisDe().isEmpty()) {
            throw new IllegalArgumentException(ORIGINE_INCOHERENTE);
        }
        if (cloture.filter(fin -> fin.fin().isBefore(ouverture.debut())).isPresent()) {
            throw ValidationEchouee.surLeChamp("fin", FIN_ANTERIEURE_DEBUT);
        }
        return new Eclosion(identite, ouverture, perimetre, new Suivi(List.of(), cloture, 0));
    }

    /** Ajuste lieux et mesures d'une éclosion ouverte (règle 5). */
    public void ajuster(Perimetre nouveau) {
        exigerOuverte();
        perimetre = Objects.requireNonNull(nouveau, "nouveau");
        version++;
    }

    /** Rattache un cas, une seule fois, dans la borne de la fiche (règle 2, CA-2). */
    public void rattacher(Rattachement rattachement) {
        exigerOuverte();
        if (cas().contains(rattachement.cas())) {
            throw new CasDejaRattache();
        }
        if (rattachements.size() >= MAXIMUM_CAS) {
            throw new CasTropNombreux();
        }
        rattachements.add(rattachement);
        version++;
    }

    /** Clôture à une date qui ne précède ni le début de l'éclosion ni celui du dernier cas rattaché (règle 3, CA-3). */
    public void cloturer(Cloture nouvelle, Optional<LocalDate> debutDernierCas) {
        exigerOuverte();
        if (nouvelle.fin().isBefore(ouverture.debut())) {
            throw ValidationEchouee.surLeChamp("fin", FIN_ANTERIEURE_DEBUT);
        }
        if (debutDernierCas.filter(nouvelle.fin()::isBefore).isPresent()) {
            throw new ClotureAnterieureDernierCas();
        }
        cloture = Optional.of(nouvelle);
        version++;
    }

    public boolean estOuverte() {
        return cloture.isEmpty();
    }

    /** Cas rattachés, dans l'ordre des rattachements. */
    public Set<CasRef> cas() {
        Set<CasRef> rattaches = new LinkedHashSet<>();
        rattachements.forEach(rattachement -> rattaches.add(rattachement.cas()));
        return rattaches;
    }

    private void exigerOuverte() {
        if (!estOuverte()) {
            throw new EclosionCloturee();
        }
    }

    public EclosionId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public Ouverture ouverture() {
        return ouverture;
    }

    public Perimetre perimetre() {
        return perimetre;
    }

    /** Version à la lecture de l'agrégat : une écriture n'est acceptée que si la version stockée l'est encore. */
    public int versionLue() {
        return versionLue;
    }

    public Suivi suivi() {
        return new Suivi(rattachements, cloture, version);
    }
}

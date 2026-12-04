package ca.vinaitsolution.pci.patient.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Critères saisis : nom complet (ADR 0040 : jamais un fragment), date de naissance, valeur exacte d'un identifiant d'un type donné. */
public record CriteresRecherchePatients(Optional<String> nom, Optional<LocalDate> dateNaissance,
                                        Optional<Identifiant> identifiant, Page page) {

    public CriteresRecherchePatients {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(dateNaissance, "dateNaissance");
        Objects.requireNonNull(identifiant, "identifiant");
        Objects.requireNonNull(page, "page");
    }

    /** Identifiant recherché : code du type et valeur saisie. */
    public record Identifiant(String codeType, String valeur) {
    }

    /**
     * Dossiers parcourus (ST-38, ADR 0041) : l'écran ne propose que les dossiers courants ; le rapprochement d'un message parcourt
     * aussi les dossiers absorbés, pour ramener leurs identifiants au survivant.
     */
    public enum Perimetre {
        DOSSIERS_COURANTS,
        AVEC_ABSORBES
    }

    /** Pagination et tri demandés, et dossiers parcourus (les dossiers courants par défaut). */
    public record Page(Pagination pagination, Tri<ChampTriPatient> tri, Perimetre perimetre) {

        public Page {
            Objects.requireNonNull(perimetre, "perimetre");
        }

        public Page(Pagination pagination, Tri<ChampTriPatient> tri) {
            this(pagination, tri, Perimetre.DOSSIERS_COURANTS);
        }
    }
}

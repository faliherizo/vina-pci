package ca.vinaitsolution.pci.patient.application.vue;

import java.time.LocalDate;
import java.util.UUID;

/** Identité d'un patient remise à un export nominatif (ST-08) ; jamais d'identifiant (NAM, dossier) ni de journalisation du contenu. */
public record IdentiteVue(UUID id, String nom, String prenom, LocalDate dateNaissance) {

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "IdentiteVue[id=" + id + ", nom=***]";
    }
}

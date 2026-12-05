package ca.vinaitsolution.pci.extraction.application.vue;

import java.time.Instant;
import java.util.UUID;

/** Clé tout juste émise : le texte complet n'est remis qu'à cette réponse, puis plus jamais. */
public record CleEmiseVue(UUID id, String cle, Instant expireLe) {

    @Override
    public String toString() {
        return "CleEmiseVue[id=" + id + ", cle=***, expireLe=" + expireLe + "]";
    }
}

package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lignes rattachées à une éclosion : une référence se reconnaît à son tenant et à sa valeur, un rattachement à son tenant et à son cas
 * (justification et trace n'en font pas partie), pour qu'une collection de l'éclosion ne garde aucun doublon.
 */
class LignesEclosionJpaTest {

    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID AUTRE_TENANT = UUID.fromString("00000000-0000-4000-8000-000000000002");
    private static final UUID CAS = UUID.fromString("00000000-0000-4000-8000-0000000000c1");
    private static final UUID AUTRE_CAS = UUID.fromString("00000000-0000-4000-8000-0000000000c2");
    private static final Instant LE = Instant.parse("2026-12-01T10:00:00Z");

    private static RattachementJpa rattachement(UUID tenant, UUID cas, String justification) {
        return new RattachementJpa(tenant, new RattachementJpa.Colonnes(cas, justification, "conseillere", LE));
    }

    @Test
    void doitReconnaitreUneReferenceParSonTenantEtSaValeur() {
        // Arrange
        ReferenceJpa reference = new ReferenceJpa(TENANT, CAS);

        // Act
        Set<ReferenceJpa> references = Set.of(reference);

        // Assert
        assertThat(references).contains(new ReferenceJpa(TENANT, CAS))
                .doesNotContain(new ReferenceJpa(AUTRE_TENANT, CAS), new ReferenceJpa(TENANT, AUTRE_CAS));
        assertThat(reference).isEqualTo(new ReferenceJpa(TENANT, CAS)).hasSameHashCodeAs(new ReferenceJpa(TENANT, CAS))
                .isNotEqualTo(new ReferenceJpa(TENANT, AUTRE_CAS)).isNotEqualTo(CAS);
        assertThat(reference.hashCode()).isNotEqualTo(new ReferenceJpa(TENANT, AUTRE_CAS).hashCode());
    }

    @Test
    void doitReconnaitreUnRattachementParSonTenantEtSonCasSeulement() {
        // Arrange
        RattachementJpa rattachement = rattachement(TENANT, CAS, "Même unité");

        // Act
        Set<RattachementJpa> rattachements = Set.of(rattachement);

        // Assert
        assertThat(rattachements).contains(rattachement(TENANT, CAS, "Autre justification"))
                .doesNotContain(rattachement(AUTRE_TENANT, CAS, "Même unité"), rattachement(TENANT, AUTRE_CAS, "Même unité"));
        assertThat(rattachement).hasSameHashCodeAs(rattachement(TENANT, CAS, "Autre justification")).isNotEqualTo(CAS);
        assertThat(rattachement.hashCode()).isNotEqualTo(rattachement(TENANT, AUTRE_CAS, "Même unité").hashCode());
    }
}

package ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/** Entité JPA de {@code analytique.parametre_ventilation} (ST-36 b) : une ligne par tenant, bornes d'âge séparées par des virgules. */
@Entity
@Table(schema = "analytique", name = "parametre_ventilation")
public class ParametreVentilationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Column(name = "bornes_age", nullable = false)
    private String bornesAge;

    protected ParametreVentilationJpa() {
    }

    public ParametreVentilationJpa(UUID locataireId, List<Integer> bornes) {
        this.locataireId = locataireId;
        redefinir(bornes);
    }

    public final void redefinir(List<Integer> bornes) {
        this.bornesAge = bornes.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public List<Integer> bornes() {
        return Arrays.stream(bornesAge.split(",")).map(Integer::valueOf).toList();
    }
}

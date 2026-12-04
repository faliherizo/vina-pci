package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresReadmission;
import ca.vinaitsolution.pci.parcours.application.vue.ReadmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;

import java.util.List;

/**
 * Mesure des réadmissions (ST-18, comme VentilationSejours : comptes agrégés et détail paginé) : séjours index sortis dans la période et
 * première admission ultérieure du même patient dans le délai, hors admissions d'un type programmé (ST-33).
 */
public interface MesureReadmissions {

    /** Nombre de séjours index : séjours de l'installation dont la sortie tombe dans la période. */
    long sejoursIndex(LocataireId locataire, CriteresReadmission criteres);

    /** Nombre de séjours index suivis d'une réadmission non programmée dans le délai, n'importe où dans le tenant. */
    long readmissions(LocataireId locataire, CriteresReadmission criteres);

    /** Détail des réadmissions, de la sortie la plus récente à la plus ancienne. */
    Page<ReadmissionVue> detail(LocataireId locataire, CriteresReadmission criteres);

    /**
     * Types d'admission distincts reçus dans le tenant (ST-33), à traduire par le tenant : quelques codes par système source, au plus
     * {@link ReferentielBorne#MAXIMUM}, triés par système puis code.
     */
    @ReferentielBorne
    List<TypeAdmissionVue> typesAdmission(LocataireId locataire);
}

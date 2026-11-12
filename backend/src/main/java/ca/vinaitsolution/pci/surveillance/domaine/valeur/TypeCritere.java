package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Types de critère connus du code (ST-03, règle 1) ; leurs paramètres sont des données du tenant. */
public enum TypeCritere {
    ORGANISME,
    SPECIMEN,
    DELAI_ADMISSION,
    EXPOSITION;

    /** Le type de ce nom, s'il existe ; jamais d'interprétation d'un type inconnu (CA-4). */
    public static Optional<TypeCritere> parNom(String nom) {
        return Arrays.stream(values()).filter(type -> type.name().equals(nom)).findFirst();
    }
}

package ca.vinaitsolution.pci.alerte.domaine.service;

import ca.vinaitsolution.pci.alerte.domaine.valeur.Contact;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Exposition;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contacts d'un patient index (ST-17, règle 2) : expositions regroupées par patient, contacts plus brefs que la durée minimale exclus,
 * le plus exposé d'abord (à durée égale, par identifiant, pour un ordre stable).
 */
public final class RegroupementContacts {

    private RegroupementContacts() {
    }

    public static List<Contact> regrouper(List<Exposition> expositions, long minutesMinimales) {
        Map<PatientRef, List<Exposition>> parPatient = expositions.stream().sorted(Comparator.comparing(Exposition::debut))
                .collect(Collectors.groupingBy(Exposition::patient, LinkedHashMap::new, Collectors.toList()));
        return parPatient.entrySet().stream().map(entree -> new Contact(entree.getKey(), entree.getValue()))
                .filter(contact -> contact.minutes() >= minutesMinimales)
                .sorted(Comparator.comparingLong(Contact::minutes).reversed().thenComparing(contact -> contact.patient().valeur()))
                .toList();
    }
}

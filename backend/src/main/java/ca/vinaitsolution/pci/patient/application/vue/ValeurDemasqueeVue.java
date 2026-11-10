package ca.vinaitsolution.pci.patient.application.vue;

/** Valeur en clair rendue après consignation au journal de consultation. */
public record ValeurDemasqueeVue(String valeur) {

    @Override
    public String toString() {
        return "ValeurDemasqueeVue[***]";
    }
}

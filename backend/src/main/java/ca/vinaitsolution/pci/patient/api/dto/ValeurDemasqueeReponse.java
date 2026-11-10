package ca.vinaitsolution.pci.patient.api.dto;

public record ValeurDemasqueeReponse(String valeur) {

    @Override
    public String toString() {
        return "ValeurDemasqueeReponse[***]";
    }
}

package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Canal fixé par le test : configuré ou non, issue rendue, envois mémorisés (charge et patient). */
public final class CanalFixe implements CanalTransmission {

    private final boolean estConfigure;
    private final Resultat resultat;
    private final List<PatientTransmis> envois = new ArrayList<>();

    public CanalFixe(boolean estConfigure, Resultat resultat) {
        this.estConfigure = estConfigure;
        this.resultat = resultat;
    }

    public static CanalFixe rendant(Issue issue) {
        return new CanalFixe(true, new Resultat(issue, Optional.empty()));
    }

    public List<PatientTransmis> envois() {
        return List.copyOf(envois);
    }

    @Override
    public boolean estConfiguree(String destination) {
        return estConfigure;
    }

    @Override
    public Resultat envoyer(String destination, ChargeTransmission charge, PatientTransmis patient) {
        envois.add(patient);
        return resultat;
    }
}

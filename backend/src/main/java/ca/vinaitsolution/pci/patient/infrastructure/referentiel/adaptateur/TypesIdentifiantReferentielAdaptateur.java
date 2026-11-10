package ca.vinaitsolution.pci.patient.infrastructure.referentiel.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.TypesIdentifiantPatient;
import ca.vinaitsolution.pci.patient.application.vue.TypeIdentifiantPatientVue;
import ca.vinaitsolution.pci.patient.application.vue.VerificationIdentifiantVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.referentiel.application.port.VerificationIdentifiants;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Couche anticorruption : le port publié du référentiel, traduit dans le vocabulaire du module patient. */
@Component
public class TypesIdentifiantReferentielAdaptateur implements TypesIdentifiantPatient {

    static final String PORTEE_INSTALLATION = "INSTALLATION";

    private final VerificationIdentifiants referentiel;

    public TypesIdentifiantReferentielAdaptateur(VerificationIdentifiants referentiel) {
        this.referentiel = referentiel;
    }

    @Override
    public Optional<VerificationIdentifiantVue> verifier(LocataireId locataire, String codeType, String valeurSaisie) {
        return referentiel.verifier(locataire, codeType, valeurSaisie)
                .map(verifie -> new VerificationIdentifiantVue(type(verifie.type()), verifie.estValide(),
                        verifie.valeurNormalisee()));
    }

    @Override
    public Optional<TypeIdentifiantPatientVue> type(LocataireId locataire, TypeIdentifiantRef type) {
        return referentiel.type(locataire, type.valeur().toString()).map(TypesIdentifiantReferentielAdaptateur::type);
    }

    private static TypeIdentifiantPatientVue type(TypeIdentifiantVue type) {
        return new TypeIdentifiantPatientVue(new TypeIdentifiantRef(type.id()),
                PORTEE_INSTALLATION.equals(type.portee()), type.caracteresVisibles(), type.estUnique(),
                type.exigeMotifDemasquage());
    }
}

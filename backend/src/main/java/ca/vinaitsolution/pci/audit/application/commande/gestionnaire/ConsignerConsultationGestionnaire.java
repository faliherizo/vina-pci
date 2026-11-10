package ca.vinaitsolution.pci.audit.application.commande.gestionnaire;

import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.domaine.entite.ConsultationSensible;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.audit.domaine.valeur.Consultation;
import ca.vinaitsolution.pci.audit.domaine.valeur.ConsultationSensibleId;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;

/** Consigne une consultation sensible, horodatée par l'horloge de la plateforme (jamais par le demandeur). */
public class ConsignerConsultationGestionnaire {

    private final ConsultationSensibleRepository journal;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public ConsignerConsultationGestionnaire(ConsultationSensibleRepository journal, GenerateurIdentifiant generateur,
                                             Horloge horloge) {
        this.journal = journal;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public void traiter(ConsignerConsultationCommande commande) {
        ConsignerConsultationCommande.Objet objet = commande.objet();
        journal.ajouter(new ConsultationSensible(new ConsultationSensibleId(generateur.nouveau()), commande.locataire(),
                commande.acteur(), new Consultation(objet.nature(), objet.patient(), objet.element(), commande.motif(),
                        horloge.maintenant())));
    }
}

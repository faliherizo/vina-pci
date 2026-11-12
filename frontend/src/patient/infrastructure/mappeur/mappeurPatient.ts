import type { CriteresRecherche, EtatIdentite, FichePatient, PagePatients, PatientResume } from "../../domaine/modele/Patient";
import type { PagePatientsDto, PatientDto, PatientResumeDto } from "../dto/PatientDto";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";

const ETATS: readonly EtatIdentite[] = ["PROVISOIRE", "CONFIRMEE", "FUSIONNEE"];

export function versPatientResume(dto: PatientResumeDto): PatientResume {
  const etatIdentite = ETATS.find((etat) => etat === dto.etatIdentite) ?? "PROVISOIRE";
  return { id: dto.id, nom: dto.nom, prenom: dto.prenom, dateNaissance: dto.dateNaissance, etatIdentite };
}

export function versFichePatient(dto: PatientDto): FichePatient {
  return {
    ...versPatientResume(dto),
    identifiants: dto.identifiants.map((identifiant) => ({
      id: identifiant.id,
      typeIdentifiantId: identifiant.typeIdentifiantId,
      valeurMasquee: identifiant.valeurMasquee,
    })),
  };
}

export function versPagePatients(dto: PagePatientsDto): PagePatients {
  return { elements: dto.elements.map(versPatientResume), page: dto.page, totalPages: dto.totalPages };
}

/** Critères → corps de la recherche ; un champ vide n'est pas transmis. */
export function versDemandeRecherche(criteres: CriteresRecherche): Record<string, unknown> {
  const nom = criteres.nom.trim();
  return {
    ...(nom.length > 0 ? { nom } : {}),
    ...(criteres.dateNaissance.length > 0 ? { dateNaissance: criteres.dateNaissance } : {}),
    page: criteres.page,
    taille: TAILLE_PAGE,
    tri: "nom",
  };
}

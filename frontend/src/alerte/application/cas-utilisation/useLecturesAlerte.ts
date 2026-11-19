import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Alerte, Contact, InstallationAlerte, Page, ParametresAlerte, Portage, RechercheContacts } from "../../domaine/modele/Alerte";
import { clesAlerte } from "../cle/clesAlerte";
import { useAlerteGateway } from "./useAlerteGateway";

export function useAlertes(page: number, enAttente: boolean): UseQueryResult<Page<Alerte>> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAlerte.file(session.locataire(), page, enAttente), queryFn: () => gateway.listerAlertes(page, enAttente) });
}

export function usePortages(patient: string, page: number): UseQueryResult<Page<Portage>> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAlerte.page(session.locataire(), patient, page), queryFn: () => gateway.listerPortages(patient, page) });
}

export function useParametresAlerte(): UseQueryResult<ParametresAlerte> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAlerte.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function useInstallationsAlerte(): UseQueryResult<readonly InstallationAlerte[]> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAlerte.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

/** Contacts du patient index pour les critères soumis (la page ne monte la liste qu'après une recherche). */
export function useContacts(patient: string, recherche: RechercheContacts): UseQueryResult<readonly Contact[]> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAlerte.recherche(session.locataire(), patient, recherche),
    queryFn: () => gateway.rechercherContacts(patient, recherche) });
}

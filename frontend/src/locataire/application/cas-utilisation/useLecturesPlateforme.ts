import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import type { Destruction, Locataire, ModuleLocataire, PageLocataires } from "../../domaine/modele/Locataire";
import { clesPlateforme } from "../cle/clesPlateforme";
import { usePlateformeGateway } from "./usePlateformeGateway";

export function useRegistreLocataires(page: number): UseQueryResult<PageLocataires> {
  const gateway = usePlateformeGateway();
  return useQuery({ queryKey: clesPlateforme.registre(page), queryFn: () => gateway.lister(page) });
}

export function useLocataire(id: string): UseQueryResult<Locataire> {
  const gateway = usePlateformeGateway();
  return useQuery({ queryKey: clesPlateforme.locataire(id), queryFn: () => gateway.lire(id) });
}

export function useDestruction(id: string): UseQueryResult<Destruction | null> {
  const gateway = usePlateformeGateway();
  return useQuery({ queryKey: clesPlateforme.destruction(id), queryFn: () => gateway.destruction(id) });
}

export function useModulesLocataire(id: string): UseQueryResult<readonly ModuleLocataire[]> {
  const gateway = usePlateformeGateway();
  return useQuery({ queryKey: clesPlateforme.modules(id), queryFn: () => gateway.modules(id) });
}

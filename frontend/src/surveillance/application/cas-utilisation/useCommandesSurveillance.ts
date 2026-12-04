import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Cas, ChoixDecision, Critere, NouvelleDefinition, SaisieCas, Simulation, Transition } from "../../domaine/modele/Surveillance";
import { clesSurveillance } from "../cle/clesSurveillance";
import { useSurveillanceGateway } from "./useSurveillanceGateway";

function useInvalidation(cle: "definitions" | "parametres" | "cas"): () => Promise<void> {
  const session = useSession();
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesSurveillance[cle](session.locataire()) });
}

export function useCreerDefinition(): UseMutationResult<string, Error, NouvelleDefinition> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (nouvelle: NouvelleDefinition) => gateway.creerDefinition(nouvelle),
    onSuccess: useInvalidation("definitions") });
}

export function useRediger(definition: string): UseMutationResult<number, Error, readonly Critere[]> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (criteres: readonly Critere[]) => gateway.rediger(definition, criteres),
    onSuccess: useInvalidation("definitions") });
}

export function usePublier(definition: string): UseMutationResult<void, Error, string> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (effetDu: string) => gateway.publier(definition, effetDu), onSuccess: useInvalidation("definitions") });
}

export function useSimuler(definition: string, numero: number): UseMutationResult<Simulation, Error, number> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (jours: number) => gateway.simuler(definition, numero, jours) });
}

/** Le seuil est relu avec les paramètres (sa clé en est un sous-ensemble). */
export function useDefinirSeuilNosocomial(): UseMutationResult<void, Error, string> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (heures: string) => gateway.definirSeuilNosocomial(heures), onSuccess: useInvalidation("parametres") });
}

export function useDesignerProgrammes(): UseMutationResult<void, Error, string | null> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (catalogue: string | null) => gateway.designer(catalogue), onSuccess: useInvalidation("parametres") });
}

export function useDesignerCataloguesWorkflow(): UseMutationResult<void, Error, { readonly etats: string | null; readonly motifs: string | null }> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: ({ etats, motifs }: { readonly etats: string | null; readonly motifs: string | null }) =>
    gateway.designerCataloguesWorkflow(etats, motifs), onSuccess: useInvalidation("parametres") });
}

export function useDefinirRegles(): UseMutationResult<void, Error, { readonly etatInitial: string; readonly transitions: readonly Transition[] }> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: ({ etatInitial, transitions }: { readonly etatInitial: string; readonly transitions: readonly Transition[] }) =>
    gateway.definirRegles(etatInitial, transitions), onSuccess: useInvalidation("parametres") });
}

export function useDeclarerCas(patient: string): UseMutationResult<string, Error, SaisieCas> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (saisie: SaisieCas) => gateway.declarerCas(patient, saisie), onSuccess: useInvalidation("cas") });
}

export function useCorrigerCas(cas: Cas): UseMutationResult<void, Error, SaisieCas> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (saisie: SaisieCas) => gateway.corrigerCas(cas.id, cas.version, saisie), onSuccess: useInvalidation("cas") });
}

export function useDeciderCas(cas: Cas): UseMutationResult<void, Error, ChoixDecision> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (choix: ChoixDecision) => gateway.deciderCas(cas.id, cas.version, choix), onSuccess: useInvalidation("cas") });
}

/** Import du jeu de référence (ST-31) : définitions et état du jeu sont relus ensuite (même préfixe de cache). */
export function useImporterJeuReference(): UseMutationResult<number, Error, void> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: () => gateway.importerJeuReference(), onSuccess: useInvalidation("definitions") });
}

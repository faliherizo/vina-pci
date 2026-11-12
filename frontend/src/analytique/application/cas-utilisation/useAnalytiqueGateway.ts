import { createContext, useContext } from "react";
import type { AnalytiqueGateway } from "../port/AnalytiqueGateway";

export const ContexteAnalytique = createContext<AnalytiqueGateway | null>(null);

export function useAnalytiqueGateway(): AnalytiqueGateway {
  const gateway = useContext(ContexteAnalytique);
  if (gateway === null) throw new Error("ContexteAnalytique absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

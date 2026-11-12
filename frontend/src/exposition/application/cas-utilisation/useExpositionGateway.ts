import { createContext, useContext } from "react";
import type { ExpositionGateway } from "../port/ExpositionGateway";

export const ContexteExposition = createContext<ExpositionGateway | null>(null);

export function useExpositionGateway(): ExpositionGateway {
  const gateway = useContext(ContexteExposition);
  if (gateway === null) throw new Error("ContexteExposition absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

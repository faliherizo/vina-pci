import { createContext, useContext } from "react";
import type { PrecautionGateway } from "../port/PrecautionGateway";

export const ContextePrecaution = createContext<PrecautionGateway | null>(null);

export function usePrecautionGateway(): PrecautionGateway {
  const gateway = useContext(ContextePrecaution);
  if (gateway === null) throw new Error("ContextePrecaution absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

import { createContext, useContext } from "react";
import type { SurveillanceGateway } from "../port/SurveillanceGateway";

export const ContexteSurveillance = createContext<SurveillanceGateway | null>(null);

export function useSurveillanceGateway(): SurveillanceGateway {
  const gateway = useContext(ContexteSurveillance);
  if (gateway === null) throw new Error("ContexteSurveillance absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

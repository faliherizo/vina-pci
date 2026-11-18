import { createContext, useContext } from "react";
import type { TransmissionGateway } from "../port/TransmissionGateway";

export const ContexteTransmission = createContext<TransmissionGateway | null>(null);

export function useTransmissionGateway(): TransmissionGateway {
  const gateway = useContext(ContexteTransmission);
  if (gateway === null) throw new Error("ContexteTransmission absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

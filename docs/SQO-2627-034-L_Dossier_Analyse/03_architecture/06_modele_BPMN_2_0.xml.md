# Modèle BPMN 2.0 — surveillance PCI

Le bloc XML ci-dessous est un modèle BPMN 2.0 minimal importable dans un outil compatible. Il doit être complété avec les événements de message, objets de données, calendriers et exceptions propres aux interfaces réelles.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<bpmn:definitions xmlns:bpmn="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  id="Definitions_PCI_Surveillance" targetNamespace="https://sqo.example/bpmn/pci">
  <bpmn:process id="Process_Surveillance_PCI" name="Traitement d'un événement de surveillance PCI" isExecutable="false">
    <bpmn:laneSet id="LaneSet_1">
      <bpmn:lane id="Lane_Source" name="Système source">
        <bpmn:flowNodeRef>StartEvent_Data</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_SendData</bpmn:flowNodeRef>
      </bpmn:lane>
      <bpmn:lane id="Lane_Platform" name="Plateforme PCI">
        <bpmn:flowNodeRef>Task_Receive</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Gateway_Valid</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Quarantine</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Normalize</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Evaluate</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Gateway_Candidate</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_NoCase</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_CreateCandidate</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Notify</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>EndEvent_Processed</bpmn:flowNodeRef>
      </bpmn:lane>
      <bpmn:lane id="Lane_PCI" name="Équipe PCI">
        <bpmn:flowNodeRef>Task_Review</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Gateway_Confirmed</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Confirm</bpmn:flowNodeRef>
        <bpmn:flowNodeRef>Task_Exclude</bpmn:flowNodeRef>
      </bpmn:lane>
    </bpmn:laneSet>
    <bpmn:startEvent id="StartEvent_Data" name="Donnée clinique disponible"/>
    <bpmn:task id="Task_SendData" name="Émettre le message"/>
    <bpmn:task id="Task_Receive" name="Réceptionner le message"/>
    <bpmn:exclusiveGateway id="Gateway_Valid" name="Message valide et identité rapprochée?"/>
    <bpmn:task id="Task_Quarantine" name="Mettre en quarantaine et consigner l'anomalie"/>
    <bpmn:task id="Task_Normalize" name="Normaliser et enregistrer l'événement"/>
    <bpmn:task id="Task_Evaluate" name="Évaluer les règles de surveillance"/>
    <bpmn:exclusiveGateway id="Gateway_Candidate" name="Cas candidat détecté?"/>
    <bpmn:task id="Task_NoCase" name="Tracer absence de cas"/>
    <bpmn:task id="Task_CreateCandidate" name="Créer le cas candidat"/>
    <bpmn:task id="Task_Review" name="Examiner le cas"/>
    <bpmn:exclusiveGateway id="Gateway_Confirmed" name="Cas confirmé?"/>
    <bpmn:task id="Task_Confirm" name="Confirmer et classifier le cas"/>
    <bpmn:task id="Task_Exclude" name="Exclure ou demander un complément"/>
    <bpmn:task id="Task_Notify" name="Créer les alertes et actualiser les rapports"/>
    <bpmn:endEvent id="EndEvent_Processed" name="Traitement tracé"/>
    <bpmn:sequenceFlow id="Flow_01" sourceRef="StartEvent_Data" targetRef="Task_SendData"/>
    <bpmn:sequenceFlow id="Flow_02" sourceRef="Task_SendData" targetRef="Task_Receive"/>
    <bpmn:sequenceFlow id="Flow_03" sourceRef="Task_Receive" targetRef="Gateway_Valid"/>
    <bpmn:sequenceFlow id="Flow_04" name="Non" sourceRef="Gateway_Valid" targetRef="Task_Quarantine"/>
    <bpmn:sequenceFlow id="Flow_05" sourceRef="Task_Quarantine" targetRef="EndEvent_Processed"/>
    <bpmn:sequenceFlow id="Flow_06" name="Oui" sourceRef="Gateway_Valid" targetRef="Task_Normalize"/>
    <bpmn:sequenceFlow id="Flow_07" sourceRef="Task_Normalize" targetRef="Task_Evaluate"/>
    <bpmn:sequenceFlow id="Flow_08" sourceRef="Task_Evaluate" targetRef="Gateway_Candidate"/>
    <bpmn:sequenceFlow id="Flow_09" name="Non" sourceRef="Gateway_Candidate" targetRef="Task_NoCase"/>
    <bpmn:sequenceFlow id="Flow_10" sourceRef="Task_NoCase" targetRef="EndEvent_Processed"/>
    <bpmn:sequenceFlow id="Flow_11" name="Oui" sourceRef="Gateway_Candidate" targetRef="Task_CreateCandidate"/>
    <bpmn:sequenceFlow id="Flow_12" sourceRef="Task_CreateCandidate" targetRef="Task_Review"/>
    <bpmn:sequenceFlow id="Flow_13" sourceRef="Task_Review" targetRef="Gateway_Confirmed"/>
    <bpmn:sequenceFlow id="Flow_14" name="Oui" sourceRef="Gateway_Confirmed" targetRef="Task_Confirm"/>
    <bpmn:sequenceFlow id="Flow_15" sourceRef="Task_Confirm" targetRef="Task_Notify"/>
    <bpmn:sequenceFlow id="Flow_16" name="Non" sourceRef="Gateway_Confirmed" targetRef="Task_Exclude"/>
    <bpmn:sequenceFlow id="Flow_17" sourceRef="Task_Exclude" targetRef="EndEvent_Processed"/>
    <bpmn:sequenceFlow id="Flow_18" sourceRef="Task_Notify" targetRef="EndEvent_Processed"/>
  </bpmn:process>
</bpmn:definitions>
```

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

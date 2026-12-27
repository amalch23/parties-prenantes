package tn.tp.dev.partieprenante.domain.event;

import tn.tp.dev.partieprenante.domain.vo.Interet;
import tn.tp.dev.partieprenante.domain.vo.Pouvoir;
import tn.tp.dev.partieprenante.domain.vo.StrategieGestion;

public record PartiePrenanteClassee(EventHeader header, Pouvoir pouvoir, Interet interet, StrategieGestion strategie) implements DomainEvent {
}

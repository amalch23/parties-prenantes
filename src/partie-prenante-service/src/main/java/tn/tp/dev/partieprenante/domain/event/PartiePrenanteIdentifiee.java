package tn.tp.dev.partieprenante.domain.event;

import tn.tp.dev.partieprenante.domain.vo.RolePartiePrenante;
import tn.tp.dev.partieprenante.domain.vo.TypePartiePrenante;

public record PartiePrenanteIdentifiee(EventHeader header, String nom, TypePartiePrenante type, RolePartiePrenante role,
                                       String email) implements DomainEvent {
}

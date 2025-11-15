package org.sdia.virementservice.entities.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.sdia.virementservice.entities.enums.BeneficiaireType;

import java.util.UUID;

@Getter
@Setter
public class Beneficiaire {
    private Long id;
    private String nom;
    private String prenom;
    private UUID rib;
    @Enumerated(EnumType.STRING)
    private BeneficiaireType type;
}

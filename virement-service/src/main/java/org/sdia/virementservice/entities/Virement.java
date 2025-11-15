package org.sdia.virementservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.sdia.virementservice.entities.enums.VirementType;
import org.sdia.virementservice.entities.model.Beneficiaire;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Virement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long beneficiaireId;
    @Transient
    private Beneficiaire beneficiaire;
    private UUID ribSource;
    private double montant;
    private String description;
    private Date dateVirement;
    @Enumerated(EnumType.STRING)
    private VirementType type;
}

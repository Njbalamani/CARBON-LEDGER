package com.carbonledger.reduction;

import com.carbonledger.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "reduction_initiatives")
public class ReductionInitiative extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "target_id")
    private ReductionTarget target;
    @Column(nullable = false)
    private String name;
    private String description;
    private String ownerName;
    private LocalDate startDate;
    private LocalDate dueDate;
    private String status = "PLANNED"; // PLANNED, IN_PROGRESS, COMPLETED, CANCELLED
    private Double estimatedReductionKgCo2e;
    private Double actualReductionKgCo2e;
}

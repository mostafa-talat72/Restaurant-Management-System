package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.*;

// Decision sent by a staff member to complete a workflow user task. true means
// approve (the BPMN variable becomes APPROVE); false means reject. It is only
// required for steps with a decision gateway (kitchen review and payment).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskDecision {
    private Boolean decision;
}

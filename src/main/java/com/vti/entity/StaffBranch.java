package com.vti.entity;

  

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "staff_branches", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","branch_id"}))
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class StaffBranch {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "staff_branch_id")
        private Integer staffBranchId;

        @ManyToOne
        @JoinColumn(name = "user_id", nullable = false)
        private User user;

        @ManyToOne
        @JoinColumn(name = "branch_id", nullable = false)
        private Branch branch;

        @Column(name = "created_at")
        private LocalDateTime createdAt;

        @Column(name = "updated_at")
        private LocalDateTime updatedAt;

        @ManyToOne
        @JoinColumn(name = "created_by")
        private User createdBy;

        @ManyToOne
        @JoinColumn(name = "updated_by")
        private User updatedBy;
    }

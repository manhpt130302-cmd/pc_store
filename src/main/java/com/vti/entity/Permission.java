package com.vti.entity;

    
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "permissions")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class Permission {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "permission_id")
        private Integer permissionId;

        @Column(name = "permission_key", nullable = false, length = 100, unique = true)
        private String permissionKey;

        private String description;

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

package com.vti.entity;



import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "role_permissions", uniqueConstraints = @UniqueConstraint(columnNames = {"role_name","permission_id"}))
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class RolePermission {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "role_permission_id")
        private Integer rolePermissionId;

        @Column(name = "role_name", nullable = false, length = 50)
        private String roleName;

        @ManyToOne
        @JoinColumn(name = "permission_id")
        private Permission permission;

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


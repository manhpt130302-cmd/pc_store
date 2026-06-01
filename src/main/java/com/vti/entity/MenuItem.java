package com.vti.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "menu_items")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class MenuItem {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "menu_id")
        private Integer menuId;

        @Column(name = "menu_name", nullable = false, length = 50)
        private String menuName;

        @Column(length = 100)
        private String title;

        private String url;

        @Column(name = "permission_key")
        private String permissionKey;

        @Enumerated(EnumType.STRING)
        private PaymentMethodEnum target; // reuse enum for demonstration (values _self/_blank not covered). Keep as string if needed.

        @ManyToOne
        @JoinColumn(name = "parent_item_id")
        private MenuItem parentItem;

        @Column(name = "display_order")
        @Builder.Default
        private Integer displayOrder = 0;

        @Column(name = "is_active")
        @Builder.Default
        private Integer isActive = 1;

        @Column(name = "is_deleted")
        @Builder.Default
        private Integer isDeleted = 0;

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

        @OneToMany(mappedBy = "parentItem")
        private List<MenuItem> children;
    }


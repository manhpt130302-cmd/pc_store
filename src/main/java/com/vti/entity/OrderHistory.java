package com.vti.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "order_history")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class OrderHistory {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "history_id")
        private Integer historyId;

        @ManyToOne
        @JoinColumn(name = "order_id")
        private Order order;

        @Column(name = "old_status")
        private String oldStatus;

        @Column(name = "new_status")
        private String newStatus;

        @Column(name = "change_type")
        private String changeType;

        @Column(name = "change_reason")
        private String changeReason;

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


package com.vti.entity;

   

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "transaction_statuses")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class TransactionStatus {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "status_id")
        private Integer statusId;

        @Column(name = "status_code", nullable = false, unique = true)
        private String statusCode;

        private String description;

        @Column(name = "created_at")
        private LocalDateTime createdAt;

        @Column(name = "updated_at")
        private LocalDateTime updatedAt;
    }


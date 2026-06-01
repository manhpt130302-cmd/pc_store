package com.vti.entity;

   

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "receipt_details")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class ReceiptDetail {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "receipt_detail_id")
        private Integer receiptDetailId;

        @ManyToOne
        @JoinColumn(name = "receipt_id")
        private Receipt receipt;

        @ManyToOne
        @JoinColumn(name = "order_id")
        private Order order;

        private BigDecimal amountApplied;

        @Column(name = "detail_type")
        private String detailType;

        @Column(name = "reference_note")
        private String referenceNote;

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

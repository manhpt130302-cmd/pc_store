package com.vti.entity;

   

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "receipts")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class Receipt {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "receipt_id")
        private Integer receiptId;

        @Column(name = "receipt_code", nullable = false, unique = true)
        private String receiptCode;

        @ManyToOne
        @JoinColumn(name = "payer_id")
        private User payer;

        @ManyToOne
        @JoinColumn(name = "branch_id")
        private Branch branch;

        private BigDecimal totalMoney;

        @Column(name = "payment_method")
        private String paymentMethod;

        @Column(name = "payment_date")
        private LocalDateTime paymentDate;

        @Column(name = "transaction_status")
        private String transactionStatus;

        private String notes;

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

        @OneToMany(mappedBy = "receipt")
        private List<ReceiptDetail> details;
    }

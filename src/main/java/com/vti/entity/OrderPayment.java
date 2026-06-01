package com.vti.entity;

  

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "order_payments", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id","receipt_id"}))
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class OrderPayment {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "order_payment_id")
        private Integer orderPaymentId;

        @ManyToOne
        @JoinColumn(name = "order_id")
        private Order order;

        @ManyToOne
        @JoinColumn(name = "receipt_id")
        private Receipt receipt;

        private BigDecimal amountPaid;

        private BigDecimal amountReturn = BigDecimal.ZERO;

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

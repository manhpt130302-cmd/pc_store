package com.vti.entity;

    

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;


    @Entity
    @Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"product_id","user_id"}))
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class Review {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "review_id")
        private Integer reviewId;

        @ManyToOne
        @JoinColumn(name = "product_id")
        private Products products;

        @ManyToOne
        @JoinColumn(name = "user_id")
        private User user;

        @Enumerated(EnumType.STRING)
        private ReviewStatus status = ReviewStatus.PENDING;

        private Integer rating;

        private String comment;

        @ManyToOne
        @JoinColumn(name = "order_id")
        private Order order;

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


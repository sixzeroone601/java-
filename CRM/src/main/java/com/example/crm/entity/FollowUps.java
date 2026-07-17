package com.example.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "follow_ups")
@SoftDelete(columnName = "deleted_at")
public class FollowUps {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "关联客户ID不能为空")
    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @Column(name = "contact_id")
    private Integer contactId;

    @NotNull(message = "跟进人ID不能为空")
    @Column(name = "sales_id", nullable = false)
    private Integer salesId;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "next_follow_date")
    private LocalDate nextFollowDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

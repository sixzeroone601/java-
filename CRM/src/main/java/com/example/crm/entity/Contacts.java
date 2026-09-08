package com.example.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "contacts")
@SoftDelete(columnName = "deleted_at")
public class Contacts {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "关联客户ID不能为空")
    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 100, message = "姓名长度不能超过100")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Size(max = 20, message = "手机号长度不能超过20")
    @Column(name = "phone", length = 20)
    private String phone;

    @Size(max = 100, message = "邮箱长度不能超过100")
    @Column(name = "email", length = 100)
    private String email;

    @Size(max = 100, message = "职位长度不能超过100")
    @Column(name = "position", length = 100)
    private String position;

    @Column(name = "is_primary", nullable = false)
    private Integer isPrimary;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

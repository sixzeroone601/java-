package com.example.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "customers")
@SoftDelete(columnName = "deleted_at")
public class Customers {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "客户公司名称不能为空")
    @Size(max = 255, message = "客户公司名称长度不能超过255")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Size(max = 100, message = "所属行业长度不能超过100")
    @Column(name = "industry", length = 100)
    private String industry;

    @Size(max = 50, message = "客户来源长度不能超过50")
    @Column(name = "source", length = 50)
    private String source;

    @Column(name = "status", nullable = false)
    private Integer status;

    @Column(name = "owner_id")
    private Integer ownerId;

    @Size(max = 255, message = "公司地址长度不能超过255")
    @Column(name = "address", length = 255)
    private String address;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

package com.example.crm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FollowUpsDto {
    private Integer id;

    @NotNull(message = "关联客户ID不能为空")
    private Integer customerId;

    private Integer contactId;

    @NotNull(message = "跟进人ID不能为空")
    private Integer salesId;

    private String content;

    private LocalDate nextFollowDate;
}

package com.example.crm.vo;

import com.example.crm.entity.FollowUps;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FollowUpsVo {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private Integer contactId;
    private String contactName;
    private Integer salesId;
    private String salesName;
    private String content;
    private LocalDate nextFollowDate;
    private LocalDateTime createdAt;

    public static FollowUpsVo from(FollowUps followUp) {
        FollowUpsVo vo = new FollowUpsVo();
        vo.setId(followUp.getId());
        vo.setCustomerId(followUp.getCustomerId());
        vo.setContactId(followUp.getContactId());
        vo.setSalesId(followUp.getSalesId());
        vo.setContent(followUp.getContent());
        vo.setNextFollowDate(followUp.getNextFollowDate());
        vo.setCreatedAt(followUp.getCreatedAt());
        return vo;
    }
}

package com.example.crm.vo;

import com.example.crm.entity.Contacts;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContactsVo {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private String name;
    private String phone;
    private String email;
    private String position;
    private Integer isPrimary;
    private String isPrimaryText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ContactsVo from(Contacts contact) {
        ContactsVo vo = new ContactsVo();
        vo.setId(contact.getId());
        vo.setCustomerId(contact.getCustomerId());
        vo.setName(contact.getName());
        vo.setPhone(contact.getPhone());
        vo.setEmail(contact.getEmail());
        vo.setPosition(contact.getPosition());
        Integer isPrimary = contact.getIsPrimary();
        vo.setIsPrimary(isPrimary);
        vo.setIsPrimaryText(isPrimary != null && isPrimary == 1 ? "是" : "否");
        vo.setCreatedAt(contact.getCreatedAt());
        vo.setUpdatedAt(contact.getUpdatedAt());
        return vo;
    }
}

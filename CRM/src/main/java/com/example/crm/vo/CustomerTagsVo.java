package com.example.crm.vo;

import com.example.crm.entity.CustomerTags;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerTagsVo {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private String tagName;
    private LocalDateTime createdAt;

    public static CustomerTagsVo from(CustomerTags tag) {
        CustomerTagsVo vo = new CustomerTagsVo();
        vo.setId(tag.getId());
        vo.setCustomerId(tag.getCustomerId());
        vo.setTagName(tag.getTagName());
        vo.setCreatedAt(tag.getCreatedAt());
        return vo;
    }
}

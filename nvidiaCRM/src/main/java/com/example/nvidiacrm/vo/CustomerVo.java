package com.example.nvidiacrm.vo;

import lombok.Data;

@Data
public class CustomerVo {
    private Long id;
    private String customerName;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
}

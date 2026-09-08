package com.example.gymmanagesystem.pojo;

import lombok.Data;
/*
create table subject
(
    id         int auto_increment
        primary key,
    name       varchar(255) null,
    time       varchar(255) null,
    timelong   varchar(255) null,
    jiaolian   varchar(255) null,
    jiaolianid varchar(255) null
)
    collate = utf8mb4_unicode_520_ci;
 */
@Data
public class Subject {
    private Integer id;
    private String name;
    private String time;
    private String timelong;
    private String jiaolian;
    private String jiaolianid;
}

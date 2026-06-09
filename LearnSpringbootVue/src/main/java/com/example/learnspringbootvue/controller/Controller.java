package com.example.learnspringbootvue.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {
    @GetMapping("/")
    public String index() {
        return "今天天气怎么样!";
    }

    /**
     * 匹配任意字符
     */
    @GetMapping("/any/**")
    public String any() {
        return "任意字符！无数层！";
    }

    @GetMapping("/anyone/*")
    public String anyone() {
        return "任意字符多一层！";
    }
}

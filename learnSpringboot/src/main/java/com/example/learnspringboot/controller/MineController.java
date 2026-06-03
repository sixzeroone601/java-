package com.example.learnspringboot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MineController {
    @RequestMapping("/index")
    public String index() {
        return "你好，世界！";
    }
}

package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class TestController {
    //    首页
    @GetMapping("/index")
    public String hello() {
        return "index";
    }

    //    添加数据
    @PostMapping("/add")
    public String add() {
        return "add";
    }

    //    删除数据
    @GetMapping("/delete")
    public String delete() {
        return "delete";
    }

    //    修改数据
    @PostMapping("/update")
    public String update() {
        return "update";
    }

    // 查询数据
    @GetMapping("/select")
    public String select() {
        return "select";
    }
}

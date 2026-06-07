package com.example.gymmanagesystem.service;

import org.springframework.stereotype.Service;

@Service
public interface DeepseekService {
    /**
     *
     * @param content 提问内容
     * @param model 模型
     * @return String 回答
     */
    String deepseek(String content,String model);
}

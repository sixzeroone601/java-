package com.example.studyproject.controller;

import com.example.studyproject.pojo.MessageRecord;
import com.example.studyproject.repository.MessageRecordRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class SendController {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MessageRecordRepository messageRecordRepository;

    /**
     * 发送单条消息并保存记录
     */
    @GetMapping("/send")
    public String send(@RequestParam String msg) {
        rabbitTemplate.convertAndSend("hello", msg);
        saveRecord(msg, "hello", "SUCCESS");
        return "已发送: " + msg;
    }

    /**
     * 批量发送消息并保存记录
     *
     * @param msg   消息内容前缀
     * @param count 发送数量，默认 10 条
     */
    @GetMapping("/sendBatch")
    public String sendBatch(@RequestParam String msg, @RequestParam(defaultValue = "10") int count) {
        for (int i = 1; i <= count; i++) {
            String content = msg + "-" + i;
            rabbitTemplate.convertAndSend("hello", content);
            saveRecord(content, "hello", "SUCCESS");
        }
        return "已批量发送 " + count + " 条消息，前缀: " + msg;
    }

    /**
     * 查询所有消息记录（按时间倒序）
     */
    @GetMapping("/records")
    public List<MessageRecord> getAllRecords() {
        return messageRecordRepository.findAllByOrderByCreateTimeDesc();
    }

    /**
     * 按关键字搜索消息记录
     */
    @GetMapping("/records/search")
    public List<MessageRecord> searchRecords(@RequestParam String keyword) {
        return messageRecordRepository.findByContentContainingOrderByCreateTimeDesc(keyword);
    }

    /**
     * 查询消息发送总数
     */
    @GetMapping("/records/count")
    public String countRecords() {
        return "消息记录总数: " + messageRecordRepository.count();
    }

    /**
     * 保存消息记录到数据库
     */
    private void saveRecord(String content, String queueName, String status) {
        MessageRecord record = new MessageRecord();
        record.setContent(content);
        record.setQueueName(queueName);
        record.setStatus(status);
        record.setCreateTime(LocalDateTime.now());
        messageRecordRepository.save(record);
    }
}
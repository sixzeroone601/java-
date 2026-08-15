package com.example.studyproject.repository;

import com.example.studyproject.pojo.MessageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRecordRepository extends JpaRepository<MessageRecord, Long> {

    /** 按关键字搜索消息记录（按时间倒序） */
    List<MessageRecord> findByContentContainingOrderByCreateTimeDesc(String keyword);

    /** 查询所有消息记录（按时间倒序） */
    List<MessageRecord> findAllByOrderByCreateTimeDesc();
}
package com.example.jxc.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 元数据对象处理器
 * 自动填充创建时间、更新时间、版本号等字段
 */
@Component
public class MetaObjectHandlerConfig implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // 创建时间
        if (metaObject.hasSetter("createdAt")) {
            strictInsertFill(metaObject, "createdAt", LocalDateTime::now, LocalDateTime.class);
        }
        // 更新时间
        if (metaObject.hasSetter("updatedAt")) {
            strictInsertFill(metaObject, "updatedAt", LocalDateTime::now, LocalDateTime.class);
        }
        // 版本号
        if (metaObject.hasSetter("version")) {
            strictInsertFill(metaObject, "version", () -> 0, Integer.class);
        }
        // 软删除标记
        if (metaObject.hasSetter("deleted")) {
            strictInsertFill(metaObject, "deleted", () -> 0, Integer.class);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时间
        if (metaObject.hasSetter("updatedAt")) {
            strictUpdateFill(metaObject, "updatedAt", LocalDateTime::now, LocalDateTime.class);
        }
    }
}
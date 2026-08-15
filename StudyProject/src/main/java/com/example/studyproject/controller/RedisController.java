package com.example.studyproject.controller;

import com.example.studyproject.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/redis")
public class RedisController {

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 写入字符串：/redis/set?key=name&value=tom
     */
    @GetMapping("/set")
    public String set(@RequestParam String key, @RequestParam String value) {
        redisUtil.set(key, value);
        return "已写入 key=" + key + ", value=" + value;
    }

    /**
     * 写入带过期时间的字符串（默认 60 秒）：/redis/setExpire?key=code&value=1234&seconds=60
     */
    @GetMapping("/setExpire")
    public String setExpire(@RequestParam String key, @RequestParam String value,
                            @RequestParam(defaultValue = "60") long seconds) {
        redisUtil.set(key, value, seconds, TimeUnit.SECONDS);
        return "已写入 key=" + key + "，将在 " + seconds + " 秒后过期";
    }

    /**
     * 读取字符串：/redis/get?key=name
     */
    @GetMapping("/get")
    public String get(@RequestParam String key) {
        String value = redisUtil.get(key);
        return value == null ? ("key=" + key + " 不存在") : ("key=" + key + ", value=" + value);
    }

    /**
     * 删除 key：/redis/delete?key=name
     */
    @GetMapping("/delete")
    public String delete(@RequestParam String key) {
        redisUtil.delete(key);
        return "已删除 key=" + key;
    }

    /**
     * 自增计数器（常用于访问次数统计）：/redis/inc?key=count
     */
    @GetMapping("/inc")
    public String inc(@RequestParam String key) {
        long value = redisUtil.increment(key, 1);
        return "key=" + key + " 当前计数=" + value;
    }

    /**
     * 写入对象（JSON 序列化）：/redis/setObject?key=user
     */
    @GetMapping("/setObject")
    public String setObject(@RequestParam String key) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", "tom");
        user.put("age", 18);
        user.put("role", "admin");
        // RedisUtil 的 hSet 可存哈希，这里用 JSON 模板直接存对象也可
        redisUtil.hSet("user:hash:" + key, "name", "tom");
        redisUtil.hSet("user:hash:" + key, "age", 18);
        return "已写入哈希对象到 user:hash:" + key;
    }
}

package com.tencent.redis.controller;
@RestController
public class RedisControllerMine {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/set")
    public String set(@RequestParam String key, @RequestParam String value) {
        redisTemplate.opsForValue().set(key, value);
        return "已存储: " + key + " = " + value;
    }

    @GetMapping("/get")
    public String get(@RequestParam String key) {
        String value = redisTemplate.opsForValue().get(key);
        return key + " = " + value;
    }
}
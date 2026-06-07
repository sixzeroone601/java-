package com.example.gymmanagesystem.service.impl;

import com.example.gymmanagesystem.service.DeepseekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * DeepSeek AI 接口实现类
 * 作用：给用户发消息 → 调用AI → 返回AI回答
 */
public class DeepseekServiceImpl implements DeepseekService {

    // 从配置文件读取：DeepSeek API密钥
    @Value("${deepseek.api.key}")
    private String key;

    // 从配置文件读取：默认使用的AI模型
    @Value("${deepseek.api.model}")
    private String model;

    // 从配置文件读取：AI接口地址
    @Value("${deepseek.api.url}")
    private String url;

    /**
     * 调用DeepSeek AI获取回答
     * @param content 用户的问题
     * @param model 要使用的模型（可以为空）
     * @return AI返回的回答
     */
    @Override
    public String deepseek(String content, String model) {

        // ======================= 1. 基础校验 =======================
        // 如果用户问题是null，转成空字符串；否则去掉前后空格
        String userContent = content == null ? "" : content.trim();

        // 如果用户没提问题，直接返回提示语
        if (userContent.isEmpty()) {
            return "我还没收到你的问题，请重新提问一次吧。";
        }

        // 如果用户没指定模型，就用配置文件里的默认模型
        String chooseModel = (model == null || model.trim().isEmpty()) ? this.model : model.trim();

        // 先拿配置文件里的API密钥
        String apiKey = this.key;

        // 如果配置文件没有，尝试从系统环境变量拿
        if (apiKey == null || apiKey.trim().isEmpty()){
            apiKey = System.getenv("DEEPSEEK_API_KEY");
        }

        // 密钥还是拿不到 → 直接抛异常，无法调用AI
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("无法获取Deepseek API密钥");
        }

        // ======================= 2. 构造发给AI的请求 =======================
        try {
            // JSON工具类：把Java对象转成JSON字符串
            ObjectMapper objectMapper = new ObjectMapper();

            // 整个请求的参数（最终会变成JSON）
            HashMap<String, Object> payload = new HashMap<>();
            payload.put("model", chooseModel);    // 使用的模型
            payload.put("stream", false);          // 关闭流式输出（一次性返回结果）

            // 消息列表：给AI的人设 + 用户问题
            ArrayList<Map<String,String>> msgs = new ArrayList<>();

            // 第一条：给AI设定角色（系统提示词）
            msgs.add(new HashMap<String,String>(){{
                put("role","system");
                put("content", """
                        你是一个健身房训练与饮食建议助手。回答要具体，可执行，并给出需要的注意事项。
                        如果用户信息中包含”系统补充信息“里列出的会员课程，请先用简短的中文总结出
                        ”该会员报名了哪些课程“，然后再结合这些课程安排来回答用户的后续问题。""");
            }});

            // 第二条：用户真正的问题
            msgs.add(new HashMap<String,String>(){{
                put("role","user");
                put("content",userContent);
            }});

            // 把消息列表放进请求参数里
            payload.put("message",msgs);

            // ======================= 3. 发送HTTP请求给AI =======================
            // 把请求对象转成JSON字符串
            String body = objectMapper.writeValueAsString(payload);

            // 建立和AI服务器的连接
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("POST");                  // 请求方式：POST
            connection.setDoOutput(true);                         // 允许输出请求体
            connection.setRequestProperty("Authorization","Bearer "+apiKey); // 身份验证
            connection.setRequestProperty("Content-Type","application/json; charset=UTF-8"); // 发送JSON

            // 把JSON数据写给AI
            OutputStream ops = connection.getOutputStream();
            ops.write(body.getBytes(StandardCharsets.UTF_8));
            ops.flush();
            ops.close();

            // ======================= 4. 获取AI返回结果 =======================
            // 获取响应状态码 200=成功
            int statusCode = connection.getResponseCode();

            // 成功就读正常流，失败读错误流
            InputStream is = statusCode >= 200 && statusCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            // 把返回结果转成字符串
            String resBody = readAll(is);

            // 如果状态码不是200，说明请求失败
            if (statusCode < 200 || statusCode >= 300){
                throw new RuntimeException("Deepseek接口请求失败，状态码:"+statusCode+",响应体:"+resBody);
            }

            // ======================= 5. 解析AI的回答 =======================
            // 把返回的JSON转成JsonNode方便读取
            JsonNode root = objectMapper.readTree(resBody);
            // 拿到AI返回的选项列表
            JsonNode choice = root.path("choice");

            // 如果有结果，就取出第一条回答
            if (choice.isArray() && !choice.isEmpty()){
                JsonNode message = choice.get(0).path("message");
                String reply = message.path("content").asText();

                // 回答不为空就返回
                if (reply != null && !reply.trim().isEmpty()){
                    return reply;
                }
            }

            // 没拿到有效回答
            throw new RuntimeException("Deepseek无法解析:choices[0].message.content为空");

        } catch (IOException e) {
            // 网络/IO异常
            throw new RuntimeException("Deepseek调用失败");
        }

    }

    /**
     * 工具方法：把输入流（服务器返回的数据）转换成字符串
     */
    private String readAll(InputStream is) throws IOException {
        if (is == null){
            return "";
        }
        StringBuilder sb = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        String line;
        while ((line = br.readLine()) != null){
            sb.append(line);
        }
        br.close();
        return sb.toString();
    }
}
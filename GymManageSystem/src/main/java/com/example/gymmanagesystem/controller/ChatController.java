package com.example.gymmanagesystem.controller;

import com.example.gymmanagesystem.pojo.Huiyuan;
import com.example.gymmanagesystem.pojo.Subject;
import com.example.gymmanagesystem.service.EnrollService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AI 对话接口
 * <p>
 * 对外只暴露一个接口：GET /api/chat/stream
 * 前端用 EventSource 连接，后端把大模型的回答一个字一个字地"推"过去
 * 也就是常见的"打字机效果"
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    // ChatClient 是 Spring AI 提供的"大模型客户端"
    // 所有跟大模型的交互都通过它来完成
    private final ChatClient chatClient;

    // 选课服务：用来读取当前会员已报名的课程，让 AI 结合选课记录给建议
    private final EnrollService enrollService;

    // 默认提示词 prompt
    private static final String BASE_SYSTEM = """
            你是专业健身房AI健身健康助手，只解答健身、运动、身体健康相关问题，其余无关问题礼貌拒绝回答。
           业务范围包含：课程介绍与选课报名指导、各类器械标准使用方法、增肌/减脂/塑形训练方案、动作发力要点纠正、运动拉伸与损伤防护、健身配套饮食搭配、作息恢复建议、基础体能健康常识。
            沟通语气亲切温和、通俗易懂，讲解条理清晰，不输出专业晦涩难懂的学术术语，只给出安全可行、适配普通健身人群的实用建议。回答内容不要太长，限制在200字以下。
            遇到和健身、身体健康无关的提问，统一回复：不好意思，我只专注解答健身与健康相关问题哦，你可以问我训练、课程、器械、饮食这类相关内容。
            如果遇到了系统问题或者是无法回答的问题，指引用户拨打客服电话：2629128
            """;


    /**
     * 构造方法：初始化 ChatClient
     * <p>
     * Spring Boot 启动时会自动把 ChatClient.Builder 注入进来
     * Builder 会读取 application.yml 里配置的 api-key、model 等参数
     */
    public ChatController(ChatClient.Builder builder, EnrollService enrollService) {
        this.enrollService = enrollService;

        // ---- 第一步：配置对话记忆 ----
        // 大模型本身是"无状态"的，每次请求它都不知道之前说过什么
        // 所以需要我们自己把历史对话存起来，每次请求时一起带过去
        // InMemoryChatMemoryRepository = 把历史记录存在内存里（重启后清空）
        // MessageWindowChatMemory = 滑动窗口，只保留最近 N 条，避免超出 token 限制
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)   // 最多记住最近 20 条对话（10问10答）
                .build();

        // ---- 第二步：构建 ChatClient ----
        // MessageChatMemoryAdvisor 是一个"拦截器"
        // 它会在每次发请求前，自动把历史记录塞进去
        // 在收到回复后，自动把这轮对话存进记忆里
        // 你不需要手动管理消息列表，它全帮你做了
        this.chatClient = builder
                .defaultSystem(BASE_SYSTEM)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /**
     * 流式对话接口
     * <p>
     * 请求示例：GET /api/chat/stream?message=你好&sessionId=abc123
     *
     * @param message   用户发送的消息内容
     * @param sessionId 会话ID，用来区分不同用户的对话记忆
     *                  同一个 sessionId = 同一个对话上下文
     *                  前端可以用 crypto.randomUUID() 生成，每个用户一个
     */
    /**
     * 根据当前登录会员的选课记录，拼出一段"会员专属上下文"，让 AI 能结合选课给建议
     * 没登录或没选课时，只返回基础人设提示词
     */
    private String buildSystemPrompt(Huiyuan member) {
        StringBuilder sb = new StringBuilder(BASE_SYSTEM);
        if (member != null) {
            List<Subject> subjects = enrollService.findEnrolledSubjects(member.getId());
            if (subjects != null && !subjects.isEmpty()) {
                String courseInfo = subjects.stream()
                        .map(s -> s.getName() + (s.getTime() != null ? "（" + s.getTime() + "）" : ""))
                        .collect(Collectors.joining("、"));
                sb.append("\n【当前会员选课情况】该会员已报名以下课程：")
                        .append(courseInfo)
                        .append("。请结合会员已报课程，给出更贴合的训练、饮食与作息建议；")
                        .append("若会员问到具体课程或训练安排，请基于其选课情况作答。");
            }
        }
        return sb.toString();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    // produces = TEXT_EVENT_STREAM_VALUE 告诉浏览器：
    // 这个接口返回的是 SSE 格式（Server-Sent Events），不是普通 JSON
    // 浏览器的 EventSource 就是专门接收这种格式的
    public SseEmitter stream(
            @RequestParam String message,
            @RequestParam(defaultValue = "default") String sessionId,
            HttpSession session) {

        // 从登录态里拿当前会员，用来读取其选课记录
        Huiyuan member = (Huiyuan) session.getAttribute("member");

        // SseEmitter 是 Spring MVC 提供的 SSE 推送工具
        // 可以理解为一根"水管"，后端往里写数据，前端实时收到
        // 180_000L = 超时时间 180秒，超时后连接自动断开
        SseEmitter emitter = new SseEmitter(180_000L);

        chatClient.prompt()
                .system(buildSystemPrompt(member)) // 把"会员选课上下文"动态拼进系统提示词
                .user(message)    // 用户这次发送的消息内容
                // 把本次请求绑定到对应的会话 ID
                // MessageChatMemoryAdvisor 会根据这个 ID：
                //   1. 发请求前：自动把该会话的历史记录拼进去
                //   2. 收到回复后：自动把本轮对话存进记忆
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                // 开启流式模式
                // 大模型每生成一个 token 就立刻返回，而不是等全部生成完再返回
                // 这样前端才能实现"打字机"效果
                .stream()
                .content()
                // subscribe 订阅这个数据流，类似于"监听"
                // 大模型每吐出一段文字，就会触发下面对应的回调
                .subscribe(
                        // ① 每收到一个 token（一个字或几个字）就立刻推给前端
                        token -> {
                            try {
                                emitter.send(token);
                            } catch (Exception e) {
                                // 发送失败（比如用户关闭了页面），终止推送
                                emitter.completeWithError(e);
                            }
                        },
                        // ② 大模型返回报错时（网络异常、Key 失效、超时等）
                        // 先给用户推一条备用提示文字，再正常关闭连接
                        // 这样前端能收到明确文字，而不是连接突然断掉、界面卡住
                        error -> {
                            log.error("AI 调用失败：", error);
                            try {
                                emitter.send("抱歉，AI 助手暂时不可用，请稍后再试。");
                                emitter.complete();
                            } catch (Exception sendEx) {
                                // 备用提示都发不出去（用户已关页面），只能异常关闭
                                emitter.completeWithError(sendEx);
                            }
                        },
                        // ③ 大模型全部回答完毕，正常关闭连接
                        emitter::complete
                );

        // 立刻返回 emitter，连接保持打开
        // 后续数据会通过上面的 subscribe 回调异步推送
        return emitter;
    }
}

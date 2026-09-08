package com.example.gymmanagesystem.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    // 不需要登录的公开接口
    private static final Set<String> PUBLIC_ENDPOINTS = Set.of(
            "/api/login",
            "/api/huiyuanLogin"
    );

    // 仅管理员可访问的接口（查询 + 增删改）
    private static final Set<String> ADMIN_ONLY_ENDPOINTS = Set.of(
            "/api/adminMain",        // 管理员仪表板
            "/api/huiyuan",          // 会员列表（含个人隐私信息）
            "/api/addHuiyuan",
            "/api/updateHuiyuanById",
            "/api/deleteHuiyuanById",
            "/api/employees",        // 员工列表
            "/api/addEmployee",
            "/api/updateEmployeeById",
            "/api/deleteEmployeeById",
            "/api/qicai",            // 器材列表
            "/api/addQicai",
            "/api/updateQicaiById",
            "/api/deleteQicaiById",
            "/api/addsubject",       // 课程增删改
            "/api/updatesubject",
            "/api/deletesubject"
    );

    // 仅会员可访问的接口
    private static final Set<String> MEMBER_ONLY_ENDPOINTS = Set.of(
            "/api/getCurrentMember",  // 获取当前会员个人信息
            "/api/mysubject",         // 查看本人选课
            "/api/addEnroll",         // 报名
            "/api/deleteEnroll"       // 退课
    );

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String uri = request.getRequestURI();

        // 0. 放行 CORS 预检请求：浏览器发 OPTIONS 时不携带 Cookie（协议规定），
        //    若在此拦截会导致预检 401，前端所有非简单请求（DELETE/PUT 等）全部失败
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 1. 公开接口直接放行（登录接口本身不需要登录）
        if (PUBLIC_ENDPOINTS.contains(uri)) {
            return true;
        }

        // 2. 其他所有 /api/** 接口都需要登录
        HttpSession session = request.getSession();
        Object admin = session.getAttribute("admin");
        Object member = session.getAttribute("member");

        if (admin == null && member == null) {
            sendError(response, 401, "请先登录");
            return false;
        }

        // 3. 管理员专属接口：会员访问 → 403
        if (ADMIN_ONLY_ENDPOINTS.contains(uri) && admin == null) {
            sendError(response, 403, "无权限，仅管理员可操作");
            return false;
        }

        // 4. 会员专属接口：管理员访问 → 403
        if (MEMBER_ONLY_ENDPOINTS.contains(uri) && member == null) {
            sendError(response, 403, "无权限，仅会员可操作");
            return false;
        }

        // 5. 通用接口（/api/logout、/api/subject GET、/api/chat/stream）→ 已登录即可
        return true;
    }

    /**
     * 返回 JSON 错误响应，同时设置正确的 HTTP 状态码
     */
    private void sendError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write("""
                {
                    "success": false,
                    "message": "%s",
                    "code": %d
                }
                """.formatted(message, code));
    }
}
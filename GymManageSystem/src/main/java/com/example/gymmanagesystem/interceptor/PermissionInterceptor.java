package com.example.gymmanagesystem.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String uri = request.getRequestURI();

        // ==============================================
        // 🔥 修复：放行 报名/取消报名 接口！！！
        // ==============================================
        if (uri.contains("/addEnroll") || uri.contains("/deleteEnroll")) {
            return true; // 会员可以报名、退课，直接放行
        }

        // 需要管理员权限的接口：包含 add / update / delete
        boolean isAdminApi =
                uri.contains("/add")
                        || uri.contains("/update")
                        || uri.contains("/delete");

        if (isAdminApi) {
            HttpSession session = request.getSession();
            Object admin = session.getAttribute("admin");
            Object member = session.getAttribute("member");

            // 如果没有登录 → 拦截
            if (admin == null && member == null) {
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write("""
                        {
                            "success": false,
                            "message": "请先登录",
                            "code": 401
                        }
                        """);
                return false;
            }

            // 如果是会员 → 拦截（会员不能增删改）
            if (member != null) {
                response.setContentType("application/json;charset=utf-8");
                response.getWriter().write("""
                        {
                            "success": false,
                            "message": "无权限，仅管理员可操作",
                            "code": 403
                        }
                        """);
                return false;
            }
        }

        return true;
    }
}
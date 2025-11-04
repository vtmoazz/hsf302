package org.example.practicepefa25.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.practicepefa25.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * LoginInterceptor - Kiểm tra authentication cho mọi requests
 * Đề bài yêu cầu:
 * - Use Spring Interceptor to check all requests
 * - If the user has not logged in → automatically redirect to the login page
 * - Block tất cả requests NGOẠI TRỪ: /login và /
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Lấy URI của request
        String uri = request.getRequestURI();

        // Cho phép truy cập các trang sau KHÔNG CẦN login:
        // - / (trang chủ - có thể redirect về login)
        // - /login (trang login)
        // - /css/**, /js/**, /images/** (static resources)
        if (uri.equals("/") || uri.equals("/login") ||
                uri.startsWith("/css/") || uri.startsWith("/js/") ||
                uri.startsWith("/images/") || uri.startsWith("/static/")) {
            return true; // Cho phép truy cập
        }

        // Kiểm tra session
        HttpSession session = request.getSession(false);

        // Nếu chưa có session hoặc chưa login → redirect về login
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect("/login");
            return false; // Chặn request
        }

        // Đã login → kiểm tra user có trong session không
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            response.sendRedirect("/login");
            return false;
        }

        // Kiểm tra quyền truy cập theo URI và role
        // Manager: có thể truy cập /students và /departments
        // Staff: chỉ có thể truy cập /students
        if (uri.startsWith("/departments")) {
            // Chỉ Manager mới truy cập được /departments
            if (loggedInUser.getRole() != 1) {
                // Không phải Manager → redirect về students
                response.sendRedirect("/students?error=permission");
                return false;
            }
        }

        // Cho phép truy cập
        return true;
    }
}
package org.example.practicepefa25.controller;

import jakarta.servlet.http.HttpSession;
import org.example.practicepefa25.entity.User;
import org.example.practicepefa25.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * LoginController - Xử lý Login và Logout
 */
@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    /**
     * Trang chủ - Redirect về login nếu chưa đăng nhập
     */
    @GetMapping("/")
    public String home(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            // Đã login → redirect về students
            return "redirect:/students";
        }
        // Chưa login → redirect về login
        return "redirect:/login";
    }

    /**
     * Hiển thị trang login
     * GET /login
     */
    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {
        // Nếu đã login rồi → redirect về students
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            return "redirect:/students";
        }
        return "login";
    }

    /**
     * Xử lý login
     * POST /login
     *
     * Đề bài yêu cầu:
     * - Nếu role = Guest → "You have no permission to access this function!"
     * - Nếu sai username/password → "username or password is invalid!"
     */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        // Validate login credentials
        User user = userService.login(username, password);

        // Case 1: Sai username hoặc password
        if (user == null) {
            model.addAttribute("error", "username or password is invalid!");
            return "login";
        }

        // Case 2: Role = Guest (không có quyền truy cập)
        if (!userService.hasPermission(user)) {
            model.addAttribute("error", "You have no permission to access this function!");
            return "login";
        }

        // Case 3: Login thành công (Manager hoặc Staff)
        // Lưu user vào session
        session.setAttribute("loggedInUser", user);

        // Redirect về trang students
        return "redirect:/students";
    }

    /**
     * Logout
     * GET /logout
     *
     * Đề bài yêu cầu:
     * - Remove session info and redirect to login page
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // Xóa session
        session.invalidate();

        // Redirect về login
        return "redirect:/login";
    }
}
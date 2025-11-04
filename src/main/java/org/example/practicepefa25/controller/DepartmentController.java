package org.example.practicepefa25.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.entity.User;
import org.example.practicepefa25.service.DepartmentService;
import org.example.practicepefa25.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DepartmentController - Xử lý CRUD Departments
 *
 * CHỈ MANAGER mới truy cập được
 * Interceptor đã check quyền truy cập
 */
@Controller
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    /**
     * Trang Department Management
     * GET /departments
     * CHỈ MANAGER truy cập được
     */
    @GetMapping
    public String departmentManagementPage(HttpSession session, Model model) {
        // Lấy user từ session
        User user = (User) session.getAttribute("loggedInUser");

        // Double check: Chỉ Manager mới truy cập
        if (!userService.isManager(user)) {
            return "redirect:/students?error=permission";
        }

        // Load tất cả departments
        List<Department> departments = departmentService.getAllDepartments();
        model.addAttribute("departments", departments);

        // Thêm department object rỗng cho form Add
        model.addAttribute("department", new Department());

        // Thêm user info
        model.addAttribute("loggedInUser", user);

        // 🔥 FIX: Thêm editMode = false khi vào trang lần đầu
        model.addAttribute("editMode", false);

        return "departmentManagement";
    }

    /**
     * Add Department
     * POST /departments/add
     * CHỈ MANAGER được phép
     */
    @PostMapping("/add")
    public String addDepartment(@Valid @ModelAttribute("department") Department department,
                                BindingResult result,
                                HttpSession session,
                                Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Double check: Chỉ Manager mới được add
        if (!userService.isManager(user)) {
            return "redirect:/students?error=permission";
        }

        // Kiểm tra validation errors
        if (result.hasErrors()) {
            // Reload departments
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("editMode", false); // 🔥 FIX: Thêm editMode
            return "departmentManagement";
        }

        try {
            departmentService.addDepartment(department);
            return "redirect:/departments?success=added";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());

            // Reload departments
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("editMode", false); // 🔥 FIX: Thêm editMode

            return "departmentManagement";
        }
    }

    /**
     * Edit Department - Load dữ liệu để hiển thị trong form
     * GET /departments/edit/{id}
     */
    @GetMapping("/edit/{id}")
    public String editDepartment(@PathVariable Integer id,
                                 HttpSession session,
                                 Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Double check: Chỉ Manager mới được edit
        if (!userService.isManager(user)) {
            return "redirect:/students?error=permission";
        }

        Department department = departmentService.findById(id);
        if (department == null) {
            return "redirect:/departments?error=notfound";
        }

        // Load tất cả departments
        List<Department> departments = departmentService.getAllDepartments();
        model.addAttribute("departments", departments);
        model.addAttribute("department", department);
        model.addAttribute("loggedInUser", user);
        model.addAttribute("editMode", true);

        return "departmentManagement";
    }

    /**
     * Update Department
     * POST /departments/update/{id}
     * CHỈ MANAGER được phép
     */
    @PostMapping("/update/{id}")
    public String updateDepartment(@PathVariable Integer id,
                                   @Valid @ModelAttribute("department") Department department,
                                   BindingResult result,
                                   HttpSession session,
                                   Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Double check: Chỉ Manager mới được update
        if (!userService.isManager(user)) {
            return "redirect:/students?error=permission";
        }

        // Kiểm tra validation errors
        if (result.hasErrors()) {
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("editMode", true);
            return "departmentManagement";
        }

        try {
            departmentService.updateDepartment(id, department);
            return "redirect:/departments?success=updated";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());

            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("editMode", true);

            return "departmentManagement";
        }
    }

    /**
     * Delete Department
     * GET /departments/delete/{id}
     * CHỈ MANAGER được phép
     */
    @GetMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Integer id,
                                   HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        // Double check: Chỉ Manager mới được delete
        if (!userService.isManager(user)) {
            return "redirect:/students?error=permission";
        }

        try {
            departmentService.deleteDepartment(id);
            return "redirect:/departments?success=deleted";
        } catch (RuntimeException e) {
            return "redirect:/departments?error=" + e.getMessage();
        }
    }
}
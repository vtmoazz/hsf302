package org.example.practicepefa25.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.entity.Student;
import org.example.practicepefa25.entity.User;
import org.example.practicepefa25.service.DepartmentService;
import org.example.practicepefa25.service.StudentService;
import org.example.practicepefa25.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * StudentController - Xử lý CRUD Students
 *
 * Phân quyền:
 * - Manager: Chỉ XEM top 5 students (GPA cao nhất) + button đi tới Department page
 * - Staff: Full CRUD + Pagination (5 students/page)
 */
@Controller
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    /**
     * Trang Student Management
     * GET /students
     *
     * - Manager: Hiển thị top 5 students by GPA (no pagination)
     * - Staff: Hiển thị tất cả students với pagination (5/page)
     */
    @GetMapping
    public String studentManagementPage(@RequestParam(defaultValue = "0") int page,
                                        HttpSession session,
                                        Model model) {
        // Lấy user từ session
        User user = (User) session.getAttribute("loggedInUser");

        // Load departments cho dropdown
        List<Department> departments = departmentService.getAllDepartments();
        model.addAttribute("departments", departments);

        // Thêm user info vào model
        model.addAttribute("loggedInUser", user);

        // Thêm editMode = false (mặc định là Add mode)
        model.addAttribute("editMode", false);

        // Kiểm tra role và hiển thị tương ứng
        if (userService.isManager(user)) {
            // Manager: Top 5 students by GPA
            List<Student> top5Students = studentService.getTop5StudentsByGpa();
            model.addAttribute("students", top5Students);
            model.addAttribute("isManager", true);
            model.addAttribute("isStaff", false);
            model.addAttribute("studentPage", null); // Manager không có pagination
        } else if (userService.isStaff(user)) {
            // Staff: Pagination
            Page<Student> studentPage = studentService.getAllStudentsWithPagination(page, 5);
            model.addAttribute("studentPage", studentPage);
            model.addAttribute("students", studentPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", studentPage.getTotalPages());
            model.addAttribute("isStaff", true);
            model.addAttribute("isManager", false);
        }

        // Thêm student object rỗng cho form Add
        model.addAttribute("student", new Student());

        return "studentManagement";
    }

    /**
     * Add Student
     * POST /students/add
     * CHỈ STAFF được phép
     */
    @PostMapping("/add")
    public String addStudent(@Valid @ModelAttribute("student") Student student,
                             BindingResult result,
                             @RequestParam(value = "departmentId", required = false) Integer departmentId,
                             HttpSession session,
                             Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Chỉ Staff mới được add
        if (!userService.isStaff(user)) {
            return "redirect:/students?error=permission";
        }

        // 🔥 FIX: Validate departmentId TRƯỚC KHI validate @Valid
        if (departmentId == null) {
            result.rejectValue("department", "error.student", "Department is required!");
        } else {
            Department department = departmentService.findById(departmentId);
            if (department == null) {
                result.rejectValue("department", "error.student", "Department not found!");
            } else {
                // Set department vào student TRƯỚC KHI validate
                student.setDepartment(department);
            }
        }

        // Kiểm tra validation errors
        if (result.hasErrors()) {
            // Reload departments và students
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("isStaff", true);
            model.addAttribute("isManager", false);
            model.addAttribute("editMode", false);

            Page<Student> studentPage = studentService.getAllStudentsWithPagination(0, 5);
            model.addAttribute("studentPage", studentPage);
            model.addAttribute("students", studentPage.getContent());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", studentPage.getTotalPages());

            return "studentManagement";
        }

        try {
            // Add student
            studentService.addStudent(student, user.getUsername());

            return "redirect:/students?success=added";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());

            // Reload data
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("isStaff", true);
            model.addAttribute("isManager", false);
            model.addAttribute("editMode", false);

            Page<Student> studentPage = studentService.getAllStudentsWithPagination(0, 5);
            model.addAttribute("studentPage", studentPage);
            model.addAttribute("students", studentPage.getContent());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", studentPage.getTotalPages());

            return "studentManagement";
        }
    }

    /**
     * Edit Student - Load dữ liệu để hiển thị trong form
     * GET /students/edit/{id}
     */
    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable Integer id,
                              HttpSession session,
                              Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Chỉ Staff mới được edit
        if (!userService.isStaff(user)) {
            return "redirect:/students?error=permission";
        }

        Student student = studentService.findById(id);
        if (student == null) {
            return "redirect:/students?error=notfound";
        }

        // Kiểm tra ownership
        if (!student.getCreatedBy().equals(user.getUsername())) {
            return "redirect:/students?error=ownership";
        }

        // Load departments
        List<Department> departments = departmentService.getAllDepartments();
        model.addAttribute("departments", departments);
        model.addAttribute("student", student);
        model.addAttribute("loggedInUser", user);
        model.addAttribute("isStaff", true);
        model.addAttribute("isManager", false);
        model.addAttribute("editMode", true);

        // Load students list
        Page<Student> studentPage = studentService.getAllStudentsWithPagination(0, 5);
        model.addAttribute("studentPage", studentPage);
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", studentPage.getTotalPages());

        return "studentManagement";
    }

    /**
     * Update Student
     * POST /students/update/{id}
     * CHỈ STAFF và CHỈ student do mình tạo
     */
    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable Integer id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult result,
                                @RequestParam(value = "departmentId", required = false) Integer departmentId,
                                HttpSession session,
                                Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Chỉ Staff mới được update
        if (!userService.isStaff(user)) {
            return "redirect:/students?error=permission";
        }

        // 🔥 FIX: Validate departmentId TRƯỚC KHI validate @Valid
        if (departmentId == null) {
            result.rejectValue("department", "error.student", "Department is required!");
        } else {
            Department department = departmentService.findById(departmentId);
            if (department == null) {
                result.rejectValue("department", "error.student", "Department not found!");
            } else {
                // Set department vào student TRƯỚC KHI validate
                student.setDepartment(department);
            }
        }

        // Kiểm tra validation errors
        if (result.hasErrors()) {
            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("isStaff", true);
            model.addAttribute("isManager", false);
            model.addAttribute("editMode", true);

            Page<Student> studentPage = studentService.getAllStudentsWithPagination(0, 5);
            model.addAttribute("studentPage", studentPage);
            model.addAttribute("students", studentPage.getContent());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", studentPage.getTotalPages());

            return "studentManagement";
        }

        try {
            // Update student
            studentService.updateStudent(id, student, user.getUsername());

            return "redirect:/students?success=updated";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());

            List<Department> departments = departmentService.getAllDepartments();
            model.addAttribute("departments", departments);
            model.addAttribute("loggedInUser", user);
            model.addAttribute("isStaff", true);
            model.addAttribute("isManager", false);
            model.addAttribute("editMode", true);

            Page<Student> studentPage = studentService.getAllStudentsWithPagination(0, 5);
            model.addAttribute("studentPage", studentPage);
            model.addAttribute("students", studentPage.getContent());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", studentPage.getTotalPages());

            return "studentManagement";
        }
    }

    /**
     * Delete Student
     * GET /students/delete/{id}
     * CHỈ STAFF và CHỈ student do mình tạo
     */
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Integer id,
                                HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        // Chỉ Staff mới được delete
        if (!userService.isStaff(user)) {
            return "redirect:/students?error=permission";
        }

        try {
            studentService.deleteStudent(id, user.getUsername());
            return "redirect:/students?success=deleted";
        } catch (RuntimeException e) {
            return "redirect:/students?error=ownership";
        }
    }
}
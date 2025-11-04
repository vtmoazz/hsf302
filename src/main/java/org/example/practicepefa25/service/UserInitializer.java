package org.example.practicepefa25.service;

import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.entity.User;
import org.example.practicepefa25.repository.DepartmentRepository;
import org.example.practicepefa25.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * UserInitializer - Insert dữ liệu mẫu khi application chạy lần đầu
 * Đề bài yêu cầu:
 * - Tối thiểu: 2 Managers, 1 Staff, 1 Guest
 * - Sample data must be inserted automatically when the application runs for the first time
 */
@Component
public class UserInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Override
    public void run(String... args) throws Exception {
        // Chỉ insert nếu chưa có dữ liệu
        if (userRepository.count() == 0) {
            initializeUsers();
            System.out.println("Sample users have been initialized!");
        }

        // Insert departments mẫu nếu chưa có
        if (departmentRepository.count() == 0) {
            initializeDepartments();
            System.out.println(" Sample departments have been initialized!");
        }
    }

    /**
     * Khởi tạo users mẫu
     * Đề bài yêu cầu: 2 Managers, 1 Staff, 1 Guest
     */
    private void initializeUsers() {
        // Manager 1
        User manager1 = new User("manager1", "123456", 1);
        userRepository.save(manager1);

        // Manager 2
        User manager2 = new User("manager2", "123456", 1);
        userRepository.save(manager2);

        // Staff 1
        User staff1 = new User("staff1", "123456", 2);
        userRepository.save(staff1);

        // Staff 2 (thêm để test)
        User staff2 = new User("staff2", "123456", 2);
        userRepository.save(staff2);

        // Guest 1
        User guest1 = new User("guest1", "123456", 3);
        userRepository.save(guest1);

        System.out.println("📋 Initialized Users:");
        System.out.println("   - manager1 / 123456 (Manager)");
        System.out.println("   - manager2 / 123456 (Manager)");
        System.out.println("   - staff1 / 123456 (Staff)");
        System.out.println("   - staff2 / 123456 (Staff)");
        System.out.println("   - guest1 / 123456 (Guest)");
    }

    /**
     * Khởi tạo departments mẫu
     */
    private void initializeDepartments() {
        Department dept1 = new Department("Information Technology");
        departmentRepository.save(dept1);

        Department dept2 = new Department("Business Administration");
        departmentRepository.save(dept2);

        Department dept3 = new Department("Software Engineering");
        departmentRepository.save(dept3);

        Department dept4 = new Department("Data Science");
        departmentRepository.save(dept4);

        System.out.println("📋 Initialized Departments:");
        System.out.println("   - Information Technology");
        System.out.println("   - Business Administration");
        System.out.println("   - Software Engineering");
        System.out.println("   - Data Science");
    }
}
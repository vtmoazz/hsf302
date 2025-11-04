package org.example.practicepefa25.service;

import org.example.practicepefa25.entity.User;
import org.example.practicepefa25.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // ========== LOGIN & AUTHENTICATION ==========

    /**
     * Validate login credentials
     * @param username - username
     * @param password - password (plain text)
     * @return User object nếu valid, null nếu invalid
     */
    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameAndPassword(username, password);
        return userOpt.orElse(null);
    }

    /**
     * Kiểm tra user có quyền truy cập không (Manager hoặc Staff)
     * @param user - User object
     * @return true nếu là Manager hoặc Staff, false nếu là Guest
     */
    public boolean hasPermission(User user) {
        if (user == null) {
            return false;
        }
        // Chỉ Manager (role=1) và Staff (role=2) mới có quyền
        return user.getRole() == 1 || user.getRole() == 2;
    }

    /**
     * Kiểm tra user có phải Manager không
     */
    public boolean isManager(User user) {
        return user != null && user.getRole() == 1;
    }

    /**
     * Kiểm tra user có phải Staff không
     */
    public boolean isStaff(User user) {
        return user != null && user.getRole() == 2;
    }

    // ========== CRUD OPERATIONS ==========

    /**
     * Lấy tất cả users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Tìm user theo username
     */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    /**
     * Tìm user theo ID
     */
    public User findById(Integer id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * Tạo user mới
     */
    public User createUser(User user) {
        // Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists!");
        }
        return userRepository.save(user);
    }

    /**
     * Lấy danh sách users theo role
     * @param role - 1: Manager, 2: Staff, 3: Guest
     */
    public List<User> getUsersByRole(Integer role) {
        return userRepository.findByRole(role);
    }

    /**
     * Kiểm tra username đã tồn tại chưa
     */
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
}
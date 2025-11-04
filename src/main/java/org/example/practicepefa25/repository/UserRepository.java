package org.example.practicepefa25.repository;

import org.example.practicepefa25.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Tìm user theo username (dùng cho login)
    Optional<User> findByUsername(String username);

    // Kiểm tra xem username đã tồn tại chưa
    boolean existsByUsername(String username);

    // Tìm user theo username và password (dùng cho login validation)
    Optional<User> findByUsernameAndPassword(String username, String password);

    // Tìm tất cả users theo role
    // Ví dụ: findByRole(1) → tất cả Managers
    // Ví dụ: findByRole(2) → tất cả Staffs
    java.util.List<User> findByRole(Integer role);
}
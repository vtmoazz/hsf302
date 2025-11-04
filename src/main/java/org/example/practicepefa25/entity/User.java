package org.example.practicepefa25.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_accounts")
@NoArgsConstructor
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "password", length = 100, nullable = false)
    private String password;

    @Column(name = "role", nullable = false)
    private Integer role;  // 1 = Manager, 2 = Staff, 3 = Guest

    // Constructor không có id (vì id tự tăng)
    public User(String username, String password, Integer role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Helper methods để check role
    public boolean isManager() {
        return this.role == 1;
    }

    public boolean isStaff() {
        return this.role == 2;
    }

    public boolean isGuest() {
        return this.role == 3;
    }

    public String getRoleName() {
        switch (this.role) {
            case 1:
                return "Manager";
            case 2:
                return "Staff";
            case 3:
                return "Guest";
            default:
                return "Unknown";
        }
    }
}
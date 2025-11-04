// 🔥 CẢI TIẾN: Có thể thêm validate departmentId ngay trong Controller
// Cách 1: Kiểm tra departmentId != null TRƯỚC KHI validate @Valid
// Cách 2: Thêm manual check trong method addStudent()

package org.example.practicepefa25.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "students")
@NoArgsConstructor
@Data
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "studentid", length = 50, nullable = false, unique = true)
    @NotBlank(message = "Student ID is required!")
    private String studentId;

    @Column(name = "name", columnDefinition = "nvarchar(100)", nullable = false)
    @NotBlank(message = "Name is required!")
    @Size(min = 5, max = 50, message = "Name must be 5-50 characters!")
    private String name;

    @Column(name = "gpa", nullable = false)
    @NotNull(message = "GPA is required!")
    @DecimalMin(value = "0.0", message = "GPA must be between 0.0 and 10.0")
    @DecimalMax(value = "10.0", message = "GPA must be between 0.0 and 10.0")
    private Float gpa;

    // 🔥 FIX: BỎ @NotNull ở đây, validate departmentId ở Controller thay vì Entity
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "created_at", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createdAt;

    @Column(name = "updated_at", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate updatedAt;

    @Column(name = "created_by", length = 50, nullable = false)
    // 🔥 FIX: BỎ @NotBlank vì createdBy được set bởi Controller, không phải form
    private String createdBy;

    // Constructor không có id (vì id tự tăng)
    // Dùng khi Add Student
    public Student(String studentId, String name, Float gpa, Department department, String createdBy) {
        this.studentId = studentId;
        this.name = name;
        this.gpa = gpa;
        this.department = department;
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
        this.createdBy = createdBy;
    }

    // Method helper để update
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDate.now();
    }
}
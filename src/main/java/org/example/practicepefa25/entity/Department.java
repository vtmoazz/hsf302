package org.example.practicepefa25.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
@NoArgsConstructor
@Data
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "departmentname", columnDefinition = "nvarchar(100)", nullable = false)
    @NotBlank(message = "Department name is required!")
    @Size(min = 5, max = 50, message = "Department name must be 5-50 characters!")
    private String departmentName;

    // Quan hệ 1-N với Student (1 Department có nhiều Students)
    // mappedBy = "department" trỏ tới thuộc tính department bên Student
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List <Student> students = new ArrayList<>();

    // Constructor không có id (vì id tự tăng)
    public Department(String departmentName) {
        this.departmentName = departmentName;
    }
}
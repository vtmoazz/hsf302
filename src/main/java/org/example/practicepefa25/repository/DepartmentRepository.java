package org.example.practicepefa25.repository;

import org.example.practicepefa25.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    // Tìm department theo tên (để check trùng lặp khi thêm mới)
    Optional<Department> findByDepartmentName(String departmentName);

    // Kiểm tra xem department name đã tồn tại chưa
    boolean existsByDepartmentName(String departmentName);

    // Tìm department theo tên (case-insensitive)
    Optional<Department> findByDepartmentNameIgnoreCase(String departmentName);
}
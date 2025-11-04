package org.example.practicepefa25.repository;

import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    // ========== PAGINATION ==========
    // Lấy tất cả students với phân trang (dùng cho Staff)
    Page<Student> findAll(Pageable pageable);

    // Lấy students theo createdBy với phân trang
    Page<Student> findByCreatedBy(String createdBy, Pageable pageable);

    // ========== TOP 5 STUDENTS BY GPA ==========
    // Lấy top 5 students có GPA cao nhất (dùng cho Manager)
    List<Student> findTop5ByOrderByGpaDesc();

    // ========== SEARCH & FILTER ==========
    // Tìm student theo studentId (unique)
    Optional<Student> findByStudentId(String studentId);

    // Kiểm tra studentId đã tồn tại chưa (để validate khi Add)
    boolean existsByStudentId(String studentId);

    // Tìm students theo department
    List<Student> findByDepartment(Department department);

    // Tìm students theo department với phân trang
    Page<Student> findByDepartment(Department department, Pageable pageable);

    // Tìm students theo createdBy (người tạo)
    List<Student> findByCreatedBy(String createdBy);

    // ========== CUSTOM QUERIES ==========
    // Tìm students theo tên (LIKE search, case-insensitive)
    @Query("SELECT s FROM Student s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Student> searchByName(@Param("name") String name);

    // Tìm students có GPA trong khoảng
    List<Student> findByGpaBetween(Float minGpa, Float maxGpa);

    // Tìm students theo department và createdBy
    List<Student> findByDepartmentAndCreatedBy(Department department, String createdBy);

    // Đếm số students của một department
    long countByDepartment(Department department);

    // Đếm số students do một user tạo
    long countByCreatedBy(String createdBy);

    // ========== SORTING ==========
    // Sắp xếp theo GPA giảm dần
    List<Student> findAllByOrderByGpaDesc();

    // Sắp xếp theo tên
    List<Student> findAllByOrderByNameAsc();

    // Sắp xếp theo ngày tạo (mới nhất)
    List<Student> findAllByOrderByCreatedAtDesc();
}
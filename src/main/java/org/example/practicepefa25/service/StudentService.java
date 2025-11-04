package org.example.practicepefa25.service;

import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.entity.Student;
import org.example.practicepefa25.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // ========== FOR STAFF: PAGINATION ==========

    /**
     * Lấy tất cả students với pagination (cho Staff)
     * @param pageNo - Số trang (0-based)
     * @param pageSize - Số students mỗi trang (mặc định 5 theo đề bài)
     * @return Page<Student>
     */
    public Page<Student> getAllStudentsWithPagination(int pageNo, int pageSize) {
        // Sort theo GPA giảm dần
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("gpa").descending());
        return studentRepository.findAll(pageable);
    }

    /**
     * Lấy students theo createdBy với pagination
     * @param createdBy - Username của người tạo
     * @param pageNo - Số trang
     * @param pageSize - Số students mỗi trang
     */
    public Page<Student> getStudentsByCreatedByWithPagination(String createdBy, int pageNo, int pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("gpa").descending());
        return studentRepository.findByCreatedBy(createdBy, pageable);
    }

    // ========== FOR MANAGER: TOP 5 BY GPA (NO PAGINATION) ==========

    /**
     * Lấy top 5 students có GPA cao nhất (cho Manager)
     * @return List<Student> - Chỉ 5 students
     */
    public List<Student> getTop5StudentsByGpa() {
        return studentRepository.findTop5ByOrderByGpaDesc();
    }

    // ========== CRUD OPERATIONS (CHỈ STAFF) ==========

    /**
     * Lấy tất cả students (không phân trang)
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    /**
     * Tìm student theo ID
     */
    public Student findById(Integer id) {
        return studentRepository.findById(id).orElse(null);
    }

    /**
     * Tìm student theo studentId (unique)
     */
    public Student findByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId).orElse(null);
    }

    /**
     * Thêm student mới (CHỈ STAFF)
     * Validation:
     * - name: 5-50 characters
     * - gpa: 0.0 ≤ gpa ≤ 10.0
     * - created_at = updated_at = current_date
     * - created_by = logged-in username
     */
    public Student addStudent(Student student, String loggedInUsername) {
        // Kiểm tra studentId đã tồn tại chưa
        if (studentRepository.existsByStudentId(student.getStudentId())) {
            throw new RuntimeException("Student ID already exists!");
        }

        // Set created_at, updated_at, created_by
        student.setCreatedAt(LocalDate.now());
        student.setUpdatedAt(LocalDate.now());
        student.setCreatedBy(loggedInUsername);

        return studentRepository.save(student);
    }

    /**
     * Update student (CHỈ STAFF và CHỈ student do mình tạo)
     * Validation:
     * - Chỉ update được students có created_by = current username
     * - updated_at = current_date
     */
    public Student updateStudent(Integer id, Student updatedStudent, String loggedInUsername) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found!"));

        // Kiểm tra ownership: Chỉ update được student do mình tạo
        if (!existingStudent.getCreatedBy().equals(loggedInUsername)) {
            throw new RuntimeException("You can only update students created by you!");
        }

        // Kiểm tra studentId mới có trùng với student khác không
        Student studentWithSameId = findByStudentId(updatedStudent.getStudentId());
        if (studentWithSameId != null && !studentWithSameId.getId().equals(id)) {
            throw new RuntimeException("Student ID already exists!");
        }

        // Update các field
        existingStudent.setStudentId(updatedStudent.getStudentId());
        existingStudent.setName(updatedStudent.getName());
        existingStudent.setGpa(updatedStudent.getGpa());
        existingStudent.setDepartment(updatedStudent.getDepartment());
        existingStudent.setUpdatedAt(LocalDate.now());
        // Không thay đổi created_at và created_by

        return studentRepository.save(existingStudent);
    }

    /**
     * Xóa student (CHỈ STAFF và CHỈ student do mình tạo)
     */
    public void deleteStudent(Integer id, String loggedInUsername) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found!"));

        // Kiểm tra ownership: Chỉ xóa được student do mình tạo
        if (!student.getCreatedBy().equals(loggedInUsername)) {
            throw new RuntimeException("You can only delete students created by you!");
        }

        studentRepository.delete(student);
    }

    // ========== HELPER METHODS ==========

    /**
     * Lấy students theo department
     */
    public List<Student> getStudentsByDepartment(Department department) {
        return studentRepository.findByDepartment(department);
    }

    /**
     * Lấy students theo createdBy (người tạo)
     */
    public List<Student> getStudentsByCreatedBy(String createdBy) {
        return studentRepository.findByCreatedBy(createdBy);
    }

    /**
     * Kiểm tra studentId đã tồn tại chưa
     */
    public boolean isStudentIdExists(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }

    /**
     * Kiểm tra studentId đã tồn tại chưa (ngoại trừ student hiện tại khi update)
     */
    public boolean isStudentIdExistsForUpdate(String studentId, Integer currentId) {
        Student student = findByStudentId(studentId);
        return student != null && !student.getId().equals(currentId);
    }

    /**
     * Đếm số students do một user tạo
     */
    public long countStudentsByCreatedBy(String createdBy) {
        return studentRepository.countByCreatedBy(createdBy);
    }

    /**
     * Search students theo tên
     */
    public List<Student> searchStudentsByName(String name) {
        return studentRepository.searchByName(name);
    }
}
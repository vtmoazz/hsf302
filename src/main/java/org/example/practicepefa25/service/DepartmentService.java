package org.example.practicepefa25.service;

import org.example.practicepefa25.entity.Department;
import org.example.practicepefa25.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    // ========== CRUD OPERATIONS (CHỈ MANAGER) ==========

    /**
     * Lấy tất cả departments
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    /**
     * Tìm department theo ID
     */
    public Department findById(Integer id) {
        return departmentRepository.findById(id).orElse(null);
    }

    /**
     * Tìm department theo tên
     */
    public Department findByName(String departmentName) {
        return departmentRepository.findByDepartmentName(departmentName).orElse(null);
    }

    /**
     * Thêm department mới
     * Validation: department name 5-50 characters (đã có @Size trong Entity)
     * @throws RuntimeException nếu department name đã tồn tại
     */
    public Department addDepartment(Department department) {
        // Kiểm tra tên department đã tồn tại chưa
        if (departmentRepository.existsByDepartmentName(department.getDepartmentName())) {
            throw new RuntimeException("Department name already exists!");
        }

        return departmentRepository.save(department);
    }

    /**
     * Update department
     * @param id - ID của department cần update
     * @param updatedDepartment - Department object mới
     * @throws RuntimeException nếu department không tồn tại hoặc tên bị trùng
     */
    public Department updateDepartment(Integer id, Department updatedDepartment) {
        Department existingDept = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found!"));

        // Kiểm tra tên mới có trùng với department khác không
        Department deptWithSameName = findByName(updatedDepartment.getDepartmentName());
        if (deptWithSameName != null && !deptWithSameName.getId().equals(id)) {
            throw new RuntimeException("Department name already exists!");
        }

        // Update tên department
        existingDept.setDepartmentName(updatedDepartment.getDepartmentName());
        return departmentRepository.save(existingDept);
    }

    /**
     * Xóa department
     * @param id - ID của department cần xóa
     * @throws RuntimeException nếu department không tồn tại
     */
    public void deleteDepartment(Integer id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found!"));

        // Lưu ý: Nếu có students thuộc department này, có thể cần xử lý thêm
        // Hoặc set cascade = CascadeType.ALL trong Entity để tự động xóa students
        departmentRepository.delete(department);
    }

    /**
     * Kiểm tra department name đã tồn tại chưa
     */
    public boolean isDepartmentNameExists(String departmentName) {
        return departmentRepository.existsByDepartmentName(departmentName);
    }

    /**
     * Kiểm tra department name đã tồn tại chưa (ngoại trừ department hiện tại khi update)
     */
    public boolean isDepartmentNameExistsForUpdate(String departmentName, Integer currentId) {
        Department dept = findByName(departmentName);
        return dept != null && !dept.getId().equals(currentId);
    }
}
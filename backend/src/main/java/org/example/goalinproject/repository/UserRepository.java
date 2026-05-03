package org.example.goalinproject.repository;

import org.example.goalinproject.class_service_management.dto.response.StudentDTO;
import org.example.goalinproject.entity.User;

import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.enums.UserStatus;
import org.example.goalinproject.workshop_management.dto.response.UserSearchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. Tìm user bằng email (Dùng cho login/security)
    Optional<User> findByEmail(String email);

    // 2. Kiểm tra email đã tồn tại chưa (Dùng cho register/validation)
    boolean existsByEmail(String email);
    List<UserResponse> findAllById(Long id);

    @Query(value = "SELECT DISTINCT u.* FROM users u " +
            "JOIN user_roles ur ON u.id = ur.user_id " +
            "JOIN roles r ON ur.role_id = r.id " +
            "WHERE r.name = 'OFFICE_STAFF'", nativeQuery = true)
    List<User> findAvailableOperators();

    @Query(value = "SELECT u.* FROM users u " +
            "JOIN user_roles ur ON u.id = ur.user_id " +
            "JOIN roles r ON ur.role_id = r.id " +
            "WHERE r.name = :roleName", nativeQuery = true)
    List<User> findByRoles_NameNative(@Param("roleName") String roleName);

    // Tìm ID của user có email chứa keyword
    @Query("SELECT u.id FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Long> findUserIdsByEmailContaining(@Param("keyword") String keyword);
    // 3. Đếm số lượng user theo Role và Status (Dùng cho logic nghiệp vụ Admin)
    // Lưu ý: Query này yêu cầu Entity User phải có quan hệ @ManyToMany hoặc @OneToMany với roles,
    // và role phải có thuộc tính 'name'.
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName AND u.status = :status")
    long countByRoleNameAndStatus(@Param("roleName") String roleName, @Param("status") UserStatus status);

    List<User> findByRoles_Name(String roleName);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'INSTRUCTOR'")
    List<User> findAllInstructors();

    // 🔥 SỬA HÀM SEARCH: Bỏ check Role, chỉ cần có Profile là được
    @Query("SELECT new org.example.goalinproject.class_service_management.dto.response.StudentDTO(" +
            "    u.id, " +
            "    u.email, " +
            "    sp.fullName, " +
            "    sp.avatar, " +
            "    sp.phone" +
            ") " +
            "FROM User u " +
            "JOIN StudentProfiles sp ON sp.user.id = u.id " +
            "WHERE (" +
            "   LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(sp.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
            ")")
    List<StudentDTO> searchStudentsOnly(@Param("keyword") String keyword);

    // 🔥 SỬA HÀM FIND ALL: Tương tự, bỏ check Role
    @Query("SELECT new org.example.goalinproject.class_service_management.dto.response.StudentDTO(" +
            "    u.id, u.email, sp.fullName, sp.avatar, sp.phone" +
            ") " +
            "FROM User u " +
            "JOIN StudentProfiles sp ON sp.user.id = u.id")
    List<StudentDTO> findAllStudentDTOs();

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "AND r.isSystemRole = true " +
            "AND r.name NOT IN ('SUPER_ADMIN', 'OFFICE_ADMIN')")
    Page<User> searchOperators(@Param("keyword") String keyword, Pageable pageable);

    // 4. Tìm User dựa trên Email (bảng users) hoặc Số điện thoại (bảng student_profiles)
    @Query("SELECT u FROM User u " +
            "LEFT JOIN StudentProfiles sp ON sp.user.id = u.id " +
            "WHERE u.email = :identifier OR sp.phone = :identifier")
    Optional<User> findUserByEmailOrPhone(@Param("identifier") String identifier);

    @Query("""
        SELECT DISTINCT u 
        FROM User u 
        JOIN ClassEntity c ON c.instructorId = u.id 
        JOIN ClassParticipation cp ON cp.classId = c.id 
        WHERE cp.studentId = :studentId 
          AND c.blueprintId IN (
              SELECT ps.blueprintId 
              FROM PathwaySession ps 
              WHERE ps.pathwayId = (
                  SELECT ps2.pathwayId 
                  FROM PathwaySession ps2 
                  JOIN ClassEntity c2 ON c2.blueprintId = ps2.blueprintId 
                  WHERE c2.id = :currentClassId
              )
          )
    """)
    List<User> findInstructorsByStudentPathway(
            @Param("studentId") Long studentId,
            @Param("currentClassId") Long currentClassId
    );

    @Query("SELECT DISTINCT u FROM User u " +
            "LEFT JOIN u.roles r " +
            "LEFT JOIN r.permissions p " +
            "WHERE (r.isSystemRole = true OR p.name = 'IS_AFFILIATE') " +
            "AND NOT EXISTS (" +
            "    SELECT 1 FROM u.roles r_admin " +
            "    WHERE r_admin.name IN ('SUPER_ADMIN', 'OFFICE_ADMIN')" +
            ")")
    List<User> findLmsEligibleUsers();

    // 🔥 THÊM HÀM NÀY: Tìm tất cả User đang giữ quyền Admin (Giả sử Role name là ADMIN hoặc SUPER_ADMIN)
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name IN ('OFFICE_ADMIN', 'SUPER_ADMIN')")
    List<User> findAdminsToNotify();

    @Query("""
    SELECT new org.example.goalinproject.workshop_management.dto.response.UserSearchResponse(u.id, u.email, ip.fullName)
    FROM User u 
    JOIN InstructorProfile ip ON ip.user.id = u.id
    JOIN u.roles r
    WHERE r.name = 'INSTRUCTOR'
    AND (LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) 
         OR LOWER(ip.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
""")
    List<UserSearchResponse> searchInstructors(@Param("keyword") String keyword);

    @Query("""
        SELECT DISTINCT new org.example.goalinproject.workshop_management.dto.response.UserSearchResponse(u.id, u.email, COALESCE(sp.fullName, 'Chưa có tên'))
        FROM User u 
        LEFT JOIN StaffProfile sp ON sp.user.id = u.id
        JOIN u.roles r
        WHERE r.isSystemRole = true
        AND u.status = 'ACTIVE'
        AND r.name NOT IN ('SUPER_ADMIN', 'OFFICE_ADMIN')
                AND NOT EXISTS (
            SELECT 1 FROM u.roles r_admin 
            WHERE r_admin.name IN ('SUPER_ADMIN', 'OFFICE_ADMIN')
        )
             AND (LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) 
             OR (sp.fullName IS NOT NULL AND LOWER(sp.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))))
    """)
    List<UserSearchResponse> searchOperators(@Param("keyword") String keyword);

    List<User> findByStatus(UserStatus status);
}

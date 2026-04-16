package org.example.goalinproject.auth.enums;

public enum RoleType {
    SUPER_ADMIN,
    INSTRUCTOR,
    STUDENT,
    OFFICE_ADMIN,    // Quản lý văn phòng
    OFFICE_STAFF,
    ADMIN;

    // Class tĩnh này dùng để định nghĩa hằng số cho Annotation @PreAuthorize
    public static class Names {
        public static final String SUPER_ADMIN = "SUPER_ADMIN";
        public static final String INSTRUCTOR = "INSTRUCTOR";
        public static final String STUDENT = "STUDENT";
        public static final String ADMIN = "ADMIN";
        public static final String OFFICE_STAFF = "OFFICE_STAFF";
        public static final String OFFICE_ADMIN = "OFFICE_ADMIN";
    }
}

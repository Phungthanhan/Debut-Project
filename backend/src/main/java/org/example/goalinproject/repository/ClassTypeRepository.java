package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.ClassType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassTypeRepository extends JpaRepository<ClassType, Long> {

    // Tìm kiếm theo Enum Code (VD: Tìm ID của loại WORKSHOP)
    Optional<ClassType> findByCode(EClassType code);
}

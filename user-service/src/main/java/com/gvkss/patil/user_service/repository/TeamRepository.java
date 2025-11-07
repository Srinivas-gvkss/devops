package com.gvkss.patil.user_service.repository;

import com.gvkss.patil.user_service.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Team entity
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    
    /**
     * Find all active teams
     */
    List<Team> findByIsActiveTrue();
    
    /**
     * Find all active teams with pagination
     */
    Page<Team> findByIsActiveTrue(Pageable pageable);
    
    /**
     * Find teams by department ID
     */
    List<Team> findByDepartmentIdAndIsActiveTrue(Long departmentId);
    
    /**
     * Find teams by department ID with pagination
     */
    Page<Team> findByDepartmentIdAndIsActiveTrue(Long departmentId, Pageable pageable);
    
    /**
     * Find team by name and department ID
     */
    Optional<Team> findByNameAndDepartmentId(String name, Long departmentId);
    
    /**
     * Find teams by team lead ID
     */
    List<Team> findByTeamLeadIdAndIsActiveTrue(Long teamLeadId);
    
    /**
     * Search teams by name (case-insensitive)
     */
    @Query("SELECT t FROM Team t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND t.isActive = true")
    Page<Team> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Count active teams by department
     */
    long countByDepartmentIdAndIsActiveTrue(Long departmentId);
    
    /**
     * Check if team name exists in department
     */
    boolean existsByNameAndDepartmentIdAndIsActiveTrue(String name, Long departmentId);
    
    /**
     * Find teams with member count
     */
    @Query("SELECT t FROM Team t LEFT JOIN FETCH t.members m WHERE t.isActive = true")
    List<Team> findAllActiveTeamsWithMembers();
}

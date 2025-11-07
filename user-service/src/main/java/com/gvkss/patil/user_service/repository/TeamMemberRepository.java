package com.gvkss.patil.user_service.repository;

import com.gvkss.patil.user_service.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for TeamMember entity
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    
    /**
     * Find all active members of a team
     */
    List<TeamMember> findByTeamIdAndIsActiveTrue(Long teamId);
    
    /**
     * Find all teams a user belongs to
     */
    List<TeamMember> findByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Find team membership by team and user
     */
    Optional<TeamMember> findByTeamIdAndUserId(Long teamId, Long userId);
    
    /**
     * Check if user is member of team
     */
    boolean existsByTeamIdAndUserIdAndIsActiveTrue(Long teamId, Long userId);
    
    /**
     * Find team leads
     */
    List<TeamMember> findByRoleAndIsActiveTrue(String role);
    
    /**
     * Find team leads for a specific team
     */
    List<TeamMember> findByTeamIdAndRoleAndIsActiveTrue(Long teamId, String role);
    
    /**
     * Count active members in a team
     */
    long countByTeamIdAndIsActiveTrue(Long teamId);
    
    /**
     * Count total members in a team (including inactive)
     */
    long countByTeamId(Long teamId);
    
    /**
     * Find all members with their user details
     */
    @Query("SELECT tm FROM TeamMember tm JOIN FETCH tm.user u WHERE tm.team.id = :teamId AND tm.isActive = true")
    List<TeamMember> findByTeamIdWithUserDetails(@Param("teamId") Long teamId);
    
    /**
     * Find all teams a user leads
     */
    @Query("SELECT tm FROM TeamMember tm JOIN FETCH tm.team t WHERE tm.user.id = :userId AND tm.role = 'LEAD' AND tm.isActive = true")
    List<TeamMember> findTeamsLedByUser(@Param("userId") Long userId);
}

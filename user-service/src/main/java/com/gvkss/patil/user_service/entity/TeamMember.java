package com.gvkss.patil.user_service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * TeamMember entity representing the relationship between users and teams.
 * This entity manages team membership with roles and status.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "team_members",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"team_id", "user_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMember {
    
    /**
     * Unique identifier for the team membership
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Team this membership belongs to
     */
    @NotNull(message = "Team is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    @JsonBackReference
    private Team team;
    
    /**
     * User who is a member of the team
     */
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * Role within the team (LEAD or MEMBER)
     */
    @Builder.Default
    @Column(name = "role", nullable = false, length = 50)
    private String role = "MEMBER";
    
    /**
     * Whether the membership is currently active
     */
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    /**
     * Timestamp when the user joined the team
     */
    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;
    
    /**
     * Check if the membership is active
     * 
     * @return true if the membership is active
     */
    public boolean isActive() {
        return isActive != null && isActive;
    }
    
    /**
     * Check if the user is a team lead
     * 
     * @return true if the user is a team lead
     */
    public boolean isTeamLead() {
        return "LEAD".equalsIgnoreCase(role);
    }
    
    /**
     * Check if the user is a regular member
     * 
     * @return true if the user is a regular member
     */
    public boolean isMember() {
        return "MEMBER".equalsIgnoreCase(role);
    }
    
    /**
     * Activate the membership
     */
    public void activate() {
        this.isActive = true;
    }
    
    /**
     * Deactivate the membership
     */
    public void deactivate() {
        this.isActive = false;
    }
    
    /**
     * Set the user as team lead
     */
    public void setAsTeamLead() {
        this.role = "LEAD";
    }
    
    /**
     * Set the user as regular member
     */
    public void setAsMember() {
        this.role = "MEMBER";
    }
    
    /**
     * Get the display name for the role
     * 
     * @return Role display name
     */
    public String getRoleDisplayName() {
        return "LEAD".equalsIgnoreCase(role) ? "Team Lead" : "Member";
    }
    
    @Override
    public String toString() {
        return "TeamMember{" +
                "id=" + id +
                ", user=" + (user != null ? user.getFullName() : "null") +
                ", team=" + (team != null ? team.getName() : "null") +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}

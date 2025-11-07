package com.gvkss.patil.user_service.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Team entity representing teams within departments in the IT Support Ticketing System.
 * Teams are used to organize users for better ticket assignment and management.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "teams", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"name", "department_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {
    
    /**
     * Unique identifier for the team
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Team name (e.g., "Level 1 Support", "Network Team")
     */
    @NotBlank(message = "Team name is required")
    @Size(min = 2, max = 100, message = "Team name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * Team description
     */
    @Size(max = 500, message = "Team description must not exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * Department this team belongs to
     */
    @NotNull(message = "Department is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    
    /**
     * User who leads this team
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_lead_id")
    private User teamLead;
    
    /**
     * Whether the team is active
     */
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    /**
     * Timestamp when the team was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the team was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Team members
     */
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @JsonManagedReference
    private List<TeamMember> members = new ArrayList<>();
    
    /**
     * Get the number of active members in this team
     * 
     * @return The number of active members
     */
    public int getActiveMemberCount() {
        return (int) members.stream()
                .filter(TeamMember::getIsActive)
                .count();
    }
    
    /**
     * Get the number of total members in this team
     * 
     * @return The number of total members
     */
    public int getTotalMemberCount() {
        return members.size();
    }
    
    /**
     * Check if the team is active
     * 
     * @return true if the team is active
     */
    public boolean isActive() {
        return isActive != null && isActive;
    }
    
    /**
     * Activate the team
     */
    public void activate() {
        this.isActive = true;
    }
    
    /**
     * Deactivate the team
     */
    public void deactivate() {
        this.isActive = false;
    }
    
    /**
     * Add a member to this team
     * 
     * @param member The team member to add
     */
    public void addMember(TeamMember member) {
        if (member != null && !members.contains(member)) {
            members.add(member);
            member.setTeam(this);
        }
    }
    
    /**
     * Remove a member from this team
     * 
     * @param member The team member to remove
     */
    public void removeMember(TeamMember member) {
        if (member != null && members.contains(member)) {
            members.remove(member);
            member.setTeam(null);
        }
    }
    
    /**
     * Check if a user is a member of this team
     * 
     * @param user The user to check
     * @return true if the user is a member
     */
    public boolean hasMember(User user) {
        return members.stream()
                .anyMatch(member -> member.getUser().equals(user) && member.getIsActive());
    }
    
    /**
     * Get the display name for the team
     * 
     * @return Team display name
     */
    public String getDisplayName() {
        return name;
    }
    
    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", department=" + (department != null ? department.getName() : "null") +
                ", isActive=" + isActive +
                '}';
    }
}

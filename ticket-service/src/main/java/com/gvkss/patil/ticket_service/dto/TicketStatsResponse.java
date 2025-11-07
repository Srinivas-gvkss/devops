package com.gvkss.patil.ticket_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Data Transfer Object for ticket statistics.
 * Contains aggregated statistics for tickets.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketStatsResponse {
    
    /**
     * Total number of tickets
     */
    private Long totalTickets;
    
    /**
     * Number of active tickets (OPEN, IN_PROGRESS, ON_HOLD)
     */
    private Long activeTickets;
    
    /**
     * Number of open tickets
     */
    private Long openTickets;
    
    /**
     * Number of in-progress tickets
     */
    private Long inProgressTickets;
    
    /**
     * Number of resolved tickets
     */
    private Long resolvedTickets;
    
    /**
     * Number of closed tickets
     */
    private Long closedTickets;
    
    /**
     * Number of tickets on hold
     */
    private Long onHoldTickets;
    
    /**
     * Number of cancelled tickets
     */
    private Long cancelledTickets;
    
    /**
     * Number of rejected tickets
     */
    private Long rejectedTickets;
    
    /**
     * Average resolution time in hours
     */
    private Double avgResolutionTimeHours;
    
    /**
     * Average resolution time in a human-readable format
     */
    private String avgResolutionTime;
    
    /**
     * Number of overdue tickets
     */
    private Long overdueTickets;
    
    /**
     * Number of flagged tickets
     */
    private Long flaggedTickets;
    
    /**
     * Number of unassigned tickets
     */
    private Long unassignedTickets;
    
    /**
     * Tickets by priority count
     */
    private Map<String, Long> ticketsByPriority;
    
    /**
     * Tickets by category count
     */
    private Map<String, Long> ticketsByCategory;
    
    /**
     * Tickets by status count
     */
    private Map<String, Long> ticketsByStatus;
    
    /**
     * Tickets by department count
     */
    private Map<String, Long> ticketsByDepartment;
    
    /**
     * Recent activity statistics
     */
    private RecentActivity recentActivity;
    
    /**
     * Performance metrics
     */
    private PerformanceMetrics performance;
    
    /**
     * Nested class for recent activity statistics
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        
        /**
         * Tickets created today
         */
        private Long ticketsCreatedToday;
        
        /**
         * Tickets resolved today
         */
        private Long ticketsResolvedToday;
        
        /**
         * Tickets created this week
         */
        private Long ticketsCreatedThisWeek;
        
        /**
         * Tickets resolved this week
         */
        private Long ticketsResolvedThisWeek;
        
        /**
         * Tickets created this month
         */
        private Long ticketsCreatedThisMonth;
        
        /**
         * Tickets resolved this month
         */
        private Long ticketsResolvedThisMonth;
    }
    
    /**
     * Nested class for performance metrics
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceMetrics {
        
        /**
         * First response time average (hours)
         */
        private Double avgFirstResponseTime;
        
        /**
         * Resolution rate percentage
         */
        private Double resolutionRate;
        
        /**
         * Customer satisfaction average (1-5)
         */
        private Double avgSatisfactionRating;
        
        /**
         * SLA compliance percentage
         */
        private Double slaComplianceRate;
        
        /**
         * Escalation rate percentage
         */
        private Double escalationRate;
        
        /**
         * Reopened tickets percentage
         */
        private Double reopenRate;
    }
    
    /**
     * Calculate resolution rate percentage
     * 
     * @return Resolution rate as percentage
     */
    public Double getResolutionRatePercentage() {
        if (totalTickets == null || totalTickets == 0) {
            return 0.0;
        }
        
        long resolved = (resolvedTickets != null ? resolvedTickets : 0) + 
                       (closedTickets != null ? closedTickets : 0);
        
        return (double) resolved / totalTickets * 100;
    }
    
    /**
     * Calculate active tickets percentage
     * 
     * @return Active tickets as percentage
     */
    public Double getActiveRatePercentage() {
        if (totalTickets == null || totalTickets == 0) {
            return 0.0;
        }
        
        return activeTickets != null ? (double) activeTickets / totalTickets * 100 : 0.0;
    }
    
    /**
     * Format average resolution time as human-readable string
     * 
     * @param hours Hours
     * @return Formatted time string
     */
    public static String formatResolutionTime(Double hours) {
        if (hours == null || hours == 0) {
            return "0h";
        }
        
        if (hours < 1) {
            return String.format("%.0fm", hours * 60);
        } else if (hours < 24) {
            return String.format("%.1fh", hours);
        } else {
            double days = hours / 24;
            if (days < 7) {
                return String.format("%.1fd", days);
            } else {
                double weeks = days / 7;
                return String.format("%.1fw", weeks);
            }
        }
    }
    
    /**
     * Set average resolution time and format it
     * 
     * @param hours Average resolution time in hours
     */
    public void setAvgResolutionTimeHours(Double hours) {
        this.avgResolutionTimeHours = hours;
        this.avgResolutionTime = formatResolutionTime(hours);
    }
    
    /**
     * Get priority distribution as percentages
     * 
     * @return Priority distribution map
     */
    public Map<String, Double> getPriorityDistribution() {
        if (ticketsByPriority == null || totalTickets == null || totalTickets == 0) {
            return Map.of();
        }
        
        return ticketsByPriority.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> (double) entry.getValue() / totalTickets * 100
                ));
    }
    
    /**
     * Get category distribution as percentages
     * 
     * @return Category distribution map
     */
    public Map<String, Double> getCategoryDistribution() {
        if (ticketsByCategory == null || totalTickets == null || totalTickets == 0) {
            return Map.of();
        }
        
        return ticketsByCategory.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> (double) entry.getValue() / totalTickets * 100
                ));
    }
    
    /**
     * Check if there are any critical issues (high priority overdue tickets)
     * 
     * @return true if there are critical issues
     */
    public boolean hasCriticalIssues() {
        return overdueTickets != null && overdueTickets > 0;
    }
    
    /**
     * Get health score based on various metrics (0-100)
     * 
     * @return Health score
     */
    public Double getHealthScore() {
        double score = 100.0;
        
        // Reduce score for overdue tickets
        if (overdueTickets != null && totalTickets != null && totalTickets > 0) {
            double overdueRate = (double) overdueTickets / totalTickets;
            score -= overdueRate * 30; // Max 30 points deduction
        }
        
        // Reduce score for high active ticket rate
        if (activeTickets != null && totalTickets != null && totalTickets > 0) {
            double activeRate = (double) activeTickets / totalTickets;
            if (activeRate > 0.5) { // More than 50% active tickets
                score -= (activeRate - 0.5) * 20; // Max 10 points deduction
            }
        }
        
        // Reduce score for flagged tickets
        if (flaggedTickets != null && totalTickets != null && totalTickets > 0) {
            double flaggedRate = (double) flaggedTickets / totalTickets;
            score -= flaggedRate * 20; // Max 20 points deduction
        }
        
        return Math.max(0.0, Math.min(100.0, score));
    }
}

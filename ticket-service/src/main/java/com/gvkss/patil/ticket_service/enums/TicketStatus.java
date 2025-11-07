package com.gvkss.patil.ticket_service.enums;

/**
 * Enumeration for ticket statuses in the IT Support Ticketing System.
 * Defines the lifecycle states of a support ticket.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum TicketStatus {
    
    /**
     * Ticket has been created and is awaiting assignment or initial review
     */
    OPEN("Open", "Ticket is newly created and awaiting attention", true),
    
    /**
     * Ticket is currently being worked on by a support agent
     */
    IN_PROGRESS("In Progress", "Ticket is actively being worked on", true),
    
    /**
     * Ticket has been resolved but awaiting user confirmation
     */
    RESOLVED("Resolved", "Ticket has been resolved and is awaiting confirmation", false),
    
    /**
     * Ticket has been completed and closed
     */
    CLOSED("Closed", "Ticket has been completed and closed", false),
    
    /**
     * Ticket is temporarily on hold pending external dependencies
     */
    ON_HOLD("On Hold", "Ticket is temporarily suspended pending external factors", true),
    
    /**
     * Ticket has been cancelled by the user or system
     */
    CANCELLED("Cancelled", "Ticket has been cancelled and will not be worked on", false),
    
    /**
     * Ticket has been rejected due to invalid request or other reasons
     */
    REJECTED("Rejected", "Ticket has been rejected and will not be processed", false);
    
    private final String displayName;
    private final String description;
    private final boolean isActive;
    
    TicketStatus(String displayName, String description, boolean isActive) {
        this.displayName = displayName;
        this.description = description;
        this.isActive = isActive;
    }
    
    /**
     * Get the display name of the ticket status
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the description of the ticket status
     * 
     * @return The description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if the ticket status is active (requires action)
     * 
     * @return true if the status is active
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Check if the ticket can be reopened from this status
     * 
     * @return true if the ticket can be reopened
     */
    public boolean canReopen() {
        return this == RESOLVED || this == CLOSED;
    }
    
    /**
     * Check if the ticket can be closed from this status
     * 
     * @return true if the ticket can be closed
     */
    public boolean canClose() {
        return this == RESOLVED || this == IN_PROGRESS;
    }
    
    /**
     * Check if the ticket can be assigned from this status
     * 
     * @return true if the ticket can be assigned
     */
    public boolean canAssign() {
        return this == OPEN || this == IN_PROGRESS || this == ON_HOLD;
    }
    
    /**
     * Get valid transition statuses from the current status
     * 
     * @return Array of valid next statuses
     */
    public TicketStatus[] getValidTransitions() {
        switch (this) {
            case OPEN:
                return new TicketStatus[]{IN_PROGRESS, ON_HOLD, CANCELLED, REJECTED};
            case IN_PROGRESS:
                return new TicketStatus[]{RESOLVED, ON_HOLD, CANCELLED};
            case RESOLVED:
                return new TicketStatus[]{CLOSED, IN_PROGRESS};
            case ON_HOLD:
                return new TicketStatus[]{IN_PROGRESS, CANCELLED};
            case CLOSED:
                return new TicketStatus[]{OPEN}; // Reopen functionality
            case CANCELLED:
            case REJECTED:
                return new TicketStatus[]{OPEN}; // Reopen functionality
            default:
                return new TicketStatus[0];
        }
    }
    
    /**
     * Check if transition to target status is valid
     * 
     * @param targetStatus The target status to transition to
     * @return true if transition is valid
     */
    public boolean canTransitionTo(TicketStatus targetStatus) {
        for (TicketStatus validStatus : getValidTransitions()) {
            if (validStatus == targetStatus) {
                return true;
            }
        }
        return false;
    }
}

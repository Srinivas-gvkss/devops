package com.gvkss.patil.ticket_service.exception;

/**
 * Exception thrown when a ticket is not found.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public class TicketNotFoundException extends RuntimeException {
    
    /**
     * Constructs a new TicketNotFoundException with the specified detail message.
     * 
     * @param message the detail message
     */
    public TicketNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new TicketNotFoundException with the specified detail message and cause.
     * 
     * @param message the detail message
     * @param cause the cause
     */
    public TicketNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new TicketNotFoundException for a ticket ID.
     * 
     * @param ticketId the ticket ID that was not found
     * @return TicketNotFoundException instance
     */
    public static TicketNotFoundException forId(Long ticketId) {
        return new TicketNotFoundException("Ticket not found with ID: " + ticketId);
    }
    
    /**
     * Constructs a new TicketNotFoundException for a ticket number.
     * 
     * @param ticketNumber the ticket number that was not found
     * @return TicketNotFoundException instance
     */
    public static TicketNotFoundException forNumber(String ticketNumber) {
        return new TicketNotFoundException("Ticket not found with number: " + ticketNumber);
    }
}

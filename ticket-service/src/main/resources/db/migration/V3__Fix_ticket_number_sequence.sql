-- =============================================================================
-- IT Support Ticketing System - Fix Ticket Number Sequence V3
-- Reset sequence to avoid duplicates and ensure proper generation
-- =============================================================================

-- First, let's see what's in the tickets table and fix any sequence issues
DO $$
DECLARE
    max_seq_from_tickets INTEGER;
    current_seq_val INTEGER;
    target_seq_val INTEGER;
BEGIN
    -- Get the maximum sequence number from existing ticket numbers
    SELECT COALESCE(
        MAX(
            CASE 
                WHEN ticket_number ~ '^TKT-[0-9]{4}-[0-9]{6}$' 
                THEN CAST(SUBSTRING(ticket_number FROM '[0-9]{6}$') AS INTEGER)
                ELSE 0
            END
        ), 0
    ) INTO max_seq_from_tickets
    FROM tickets;
    
    -- Get current sequence value without advancing it
    SELECT last_value FROM ticket_number_seq INTO current_seq_val;
    
    -- Calculate the target sequence value (at least 1, and higher than any existing ticket)
    target_seq_val := GREATEST(max_seq_from_tickets + 1, current_seq_val + 1, 1);
    
    -- Reset sequence to the target value
    PERFORM setval('ticket_number_seq', target_seq_val, false);
    RAISE NOTICE 'Reset sequence to % (max existing: %, current was: %)', target_seq_val, max_seq_from_tickets, current_seq_val;
END $$;

-- Update the generate_ticket_number function to be more robust
CREATE OR REPLACE FUNCTION generate_ticket_number()
RETURNS TEXT AS $$
DECLARE
    year_suffix TEXT;
    sequence_num TEXT;
    new_ticket_number TEXT;
    max_attempts INTEGER := 10;
    attempt_count INTEGER := 0;
BEGIN
    LOOP
        year_suffix := TO_CHAR(CURRENT_DATE, 'YYYY');
        sequence_num := LPAD(nextval('ticket_number_seq')::TEXT, 6, '0');
        new_ticket_number := 'TKT-' || year_suffix || '-' || sequence_num;
        
        -- Check if this number already exists
        IF NOT EXISTS (SELECT 1 FROM tickets WHERE ticket_number = new_ticket_number) THEN
            RETURN new_ticket_number;
        END IF;
        
        attempt_count := attempt_count + 1;
        IF attempt_count >= max_attempts THEN
            RAISE EXCEPTION 'Could not generate unique ticket number after % attempts', max_attempts;
        END IF;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- Add a comment
COMMENT ON FUNCTION generate_ticket_number() IS 'Generates a unique ticket number with format TKT-YYYY-XXXXXX, ensuring no duplicates';

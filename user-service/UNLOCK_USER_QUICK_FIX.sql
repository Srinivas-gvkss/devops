-- Quick fix to unlock the user account that got locked during role update
-- Run this SQL script to unlock sriharsha.a@gvkss.com

UPDATE users 
SET 
    account_non_locked = true,
    locked_at = NULL,
    failed_login_attempts = 0
WHERE email = 'sriharsha.a@gvkss.com';

-- Verify the fix
SELECT 
    id,
    email,
    first_name,
    last_name,
    status,
    enabled,
    account_non_locked,
    locked_at,
    failed_login_attempts
FROM users 
WHERE email = 'sriharsha.a@gvkss.com';

UPDATE code_verify_campaign SET block_invalid=1;
UPDATE code_verify_campaign SET validate_for_blocked=1;

UPDATE feedback_campaign SET block_invalid=1;
UPDATE feedback_campaign SET validate_for_blocked=1;

UPDATE quiz_campaign SET block_invalid=1;
UPDATE quiz_campaign SET validate_for_blocked=1;

UPDATE vote_campaign SET block_invalid=1;
UPDATE vote_campaign SET validate_for_blocked=1;
UPDATE code_verify_campaign SET validate_status = 0;
UPDATE code_verify_campaign SET validate_exp_date = 0;

UPDATE code_verify_campaign
SET validate_status = 1 WHERE id IN (SELECT CodeVerifyCampaign_id
FROM verification_setting WHERE setting_name = 'STATUS');

UPDATE code_verify_campaign
SET validate_exp_date = 1 WHERE id IN (SELECT CodeVerifyCampaign_id
FROM verification_setting WHERE setting_name = 'EXPIRE_DATE');

/* Drop table if required. verification_setting will not be used since this version. */
/*DROP TABLE verification_setting;*/

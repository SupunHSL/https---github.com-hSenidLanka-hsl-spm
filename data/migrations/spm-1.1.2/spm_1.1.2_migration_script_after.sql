/**
This script has to be run after executing the 'spm_1.1.2_migration_script_before.sql' file and deploying new version (1.1.2 or higher)
 */

INSERT INTO code_verify_campaign
(id, type, end_time, fail_response, keyword, name, start_time, status, success_response, short_code_id, user_id)
 select id, type, end_time, fail_response, keyword, name, start_time, status, success_response, short_code_id, user_id from campaign;

 SELECT 'code_verify_campaign', COUNT(*) FROM code_verify_campaign;

INSERT INTO code_verify_campaign_response
(id, corelation_id, phone_number, received_time, response, status, campaign_id)
 select id, corelation_id, phone_number, received_time, response, status, campaign_id from campaign_response;

  SELECT 'code_verify_campaign_response', COUNT(*) FROM code_verify_campaign_response;

 INSERT INTO campaign_product
(id, expire_date, code, inserted_date, product_status, campaign_id)
 select id, expire_date, code, inserted_date, product_status, campaign_id from campaign_product_temp;

   SELECT 'campaign_product', COUNT(*) FROM campaign_product;

 INSERT INTO verification_setting
(CodeVerifyCampaign_id, setting_name)
 select CodeVerifyCampaign_id, setting_name from verification_setting_temp;

 SELECT 'verification_setting', COUNT(*) FROM campaign_product;

  INSERT INTO mt_message
(id, correlation_id, message, receiver, sender, sent_time, status, campaign_id)
 select id, correlation_id, message, receiver, sender, sent_time, status, campaign_id from mt_message_temp;

 SELECT 'mt_message', COUNT(*) FROM mt_message;


 INSERT INTO hms_spm.hibernate_sequences (sequence_name,sequence_next_hi_value) VALUES
 ('Campaign',((SELECT MAX(id) FROM hms_spm.code_verify_campaign) + 1));

 INSERT INTO hms_spm.hibernate_sequences (sequence_name,sequence_next_hi_value) VALUES
 ('CampaignResponse',(SELECT MAX(id) FROM hms_spm.code_verify_campaign_response) + 1);

SELECT * FROM hibernate_sequences;

DROP TABLE campaign_product_temp;
DROP TABLE verification_setting_temp;
DROP TABLE campaign_response;
DROP TABLE mt_message_temp;
DROP TABLE campaign;

SHOW TABLES;
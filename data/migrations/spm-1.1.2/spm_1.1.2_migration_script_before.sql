/**
This script has to be run before deployment of new version (1.2.2 or higher) files while tomcat server is down.
Script will rename existing tables to temporary tables.
After running the test deploy new version to create new table structure.
 */


RENAME TABLE hms_spm.campaign_product TO hms_spm.campaign_product_temp;
RENAME TABLE hms_spm.verification_setting TO hms_spm.verification_setting_temp;
RENAME TABLE hms_spm.mt_message TO hms_spm.mt_message_temp;






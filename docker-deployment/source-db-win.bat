cmd /c "docker exec -i spm-db mysql -uuser -ppassword hms_spm < ../data/setup.sql"
cmd /c "docker exec -i spm-db mysql -uuser -ppassword mysql <  ./smpp-gate/smpp-db.sql"
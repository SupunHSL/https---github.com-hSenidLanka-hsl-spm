#!/bin/bash
MSG=messenger/target/spm-messenger.war
WEB=web/target/spm-web.war
USSD=ussd/target/spm-ussd-connector.war

if [ -e "$MSG" ] && [ -e "$WEB" ] && [ -e "$USSD" ]; then
    echo "Project WAR files already exist."
else
    mvn clean install -DskipTests
fi

exit

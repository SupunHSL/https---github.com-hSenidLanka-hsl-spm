#!/usr/bin/env bash
# This script can be used to automatically build and deploy this project
# Add following lines to your ~/.bash_profile
# export TOMCAT_PATH=path to tomcat without ending slash
# export HMS_SPM_PATH=path to project without ending slash

sh $TOMCAT_PATH/bin/catalina.sh stop
cd $HMS_SPM_PATH
mvn clean install -DskipTests -o

if [ $1 = "web" ]; then
    rm -r $TOMCAT_PATH/webapps/spm-web*
    cp web/target/spm-web.war $TOMCAT_PATH/webapps
elif [ $1 = "messenger" ]; then
    rm -r $TOMCAT_PATH/webapps/spm-messenger*
    cp messenger/target/spm-messenger.war $TOMCAT_PATH/webapps
else
rm -r $TOMCAT_PATH/webapps/spm-web*
rm -r $TOMCAT_PATH/webapps/spm-messenger*
rm -r $TOMCAT_PATH/webapps/spm-ussd*
cp web/target/spm-web.war $TOMCAT_PATH/webapps
cp messenger/target/spm-messenger.war $TOMCAT_PATH/webapps
cp ussd/target/spm-ussd-connector.war $TOMCAT_PATH/webapps
fi

export JPDA_ADDRESS=5005
export JPDA_TRANSPORT=dt_socket
sh $TOMCAT_PATH/bin/catalina.sh jpda run

SMS PROMOTION MANAGER
=====================

‘SMS Promo Manager’ is a web based application developed to manage SMS based promotional campaigns.
This application allows the users to configure and manage short-code based Campaigns through a web based UI.

* Create/Edit users and user roles.
* Create/Edit short codes.
* Create/Edit Campaigns.

    > Feedback Campaigns

    > Code Verify Campaigns

    > Vote Campaigns

    > Quiz Campaigns
* Create/Edit USSD promos.

Development & test technologies
-------------------------------

* JDK 1.7.2
* Mysql 5.5.*
* Spring 3.2.2.RELEASE
* Hibernate 4.1.6.Final
* Tomcat 7.*.*
* Maven 3

Build and deployment
---------------------

*Note : Database connections and other system properties should be changed in system.properties*

1. Execute maven build.
    > mvn clean install -DskipTests
2. Create a database as configured in the system properties file.
3. Copy War files to Tomcat Server 'webapps' folder.

    > spm-messenger.war

    > spm-web.war

    > spm-ussd-connector.war
4. Start tomcat.
(deploy.sh script will execute building, copying and server starting up steps)
5. Source setup.sql file to the database.

Configure GMC Connectivity
-------------------------
1. Set 'connector' property value of 'moController' bean in the 'mvc-dispatcher-servlet.xml' file to 'gmcConnector'.
2. Set GMC configuration property fields in the 'system properties' file.
3. Create a short code from the code configured in 'modem1.id' property in 'system.properties' file of GMC Connector.

###### GMC API Details ######
>Mo receiver URL: http://localhost:8080/spm-messenger/mo-receiver
>Request protocol: HTTP POST
>Required headers: 'Content-Type: application/json'
>Sample request body: '{"message":"sample message","sender":"077XXXXXXX","gateway":"XXXX","correlationId":"7633876854","receivedTime":""}'

Configure SMPP Connectivity
--------------------------
1. Set 'connector' property value of 'moController' bean in the 'mvc-dispatcher-servlet.xml' file to 'smppConnector'.
2. Set SMPP configuration property fields in the 'system properties' file.

###### SMPP API Details ######
*It is expected that SMPP messages have been decoded by SMPP conncter*
>Mo receiver URL: http://localhost:8080/spm-messenger/mo-receiver
>Request protocol: HTTP POST
>Required headers: 'Content-Type: application/json'
>Sample request body: '{"message":"sample message","sender-address":"077XXXXXXX","recipient-address":"XXXX","operator":"","correlation-id":"","ncs-type":"","encoding":"0","version":""}'


Test sample campaign creation
-----------------------

1. Go to login page using following URL.
    > http://localhost:8080/spm-web/
2. Enter initial credentials as follows.

    > username: admin

    > password: admin

3. Create a user account from 'VENDOR' type.
4. Create a short code as defined for the connector.
5. Create a campaign and change it in to 'RUNNING' state.
*If scheduled time is in future campaign will turn into 'SCHEDULED' state when it is started. If current system time is in between current time campaigns which are in 'SCHEDULED' state will automatically start.*

Test ussd promo creation
--------------------

1. Follow authentication procedure.
2. Create vote campaign.
*One or more vote campaigns should exist*
3. Create ussd promo with existing voting campaigns

Configure Ideamart USSD connectivity
--------------------------
1. Set Ideamart configuration property fields in the 'system properties' file.

###### Ideamart USSD API Details ######
> Mo receiver URL: http://localhost:8080/spm-ussd-connector/mo-listener
>Request protocol: HTTP POST
>Required headers: 'Content-Type: application/json'
> Sample request: '"message": "#42435#","ussdOperation": "mo-init","requestId": "1466157949144","vlrAddress": "some vlr address","sessionId": "123","encoding": "440","applicationId": "APP_000001","sourceAddress": "tel:9477123654","version": "1.0"}'

Using Simulator
---------------
Simulator can be used to test GMC, SMPP SMS APIs and Ideamart USSD API.

1. Use 'java -jar hms-spm-simulator.jar' command to run simulator.
*Alternatively can use 'mvn spring-boot:run' to build and start the simulator.*
2. Visit http://localhost:8888/spm-simulator/ to access simulator UI.
3. Configure server access details in http://localhost:8888/spm-simulator/config page.

###### Simulator MT receive URLs ######
>GMC MT receiver: http://localhost:8888/spm-simulator/receive/gmc
>SMPP MT receiver: http://localhost:8888/spm-simulator/receive/smpp
>Ideamart USSD MT receiver: http://localhost:8888/spm-simulator/receive/ussd

###### Load testing support ######
This simulator can be used to log output throughput (transactions per second) while a load test.

*In such a scenarios simulator can act as listener to SPM API response senders.*

###### Steps to activate output throughput logging ######
1. Go to config page.
2. Turn off 'Enable UI updates' setting.
3. Simulator will start logging tps in standard jvm console.

# Docker Deployment

## Linux Installation

* Install Docker [**sudo apt-get install docker**]
* Install Docker Compose [**sudo apt-get install docker-compose**]

## Windows Installation

* Download and install Docker Desktop for Windows [<https://docs.docker.com/desktop/windows/install/>]

## Deployment Steps

* Open the _docker-deployment_ folder
* Execute **docker-compose up** to start the containers
* Execute the folling script to import the missing artifact to the spm-builder container
  * Windows: **_resolve-missing-artifact.bat_**
  * Linux: **_reslove-missing-artifact.sh_**
* Wait several minutes for the spm-builder container to build the WAR files. (~25 Minutes)
* Configure the connection URLs in the SPM Simulator

## Configure SPM Simulator 

* Access the SPM Simulator [<http://localhost:8888/spm-simulator/>]
* Click on 'config'
* Replace the 'localhost' in the connection URLs with the tomcat container's ip address [172.20.0.10] 
* Save the new settings

## Accessing SPM Web Application and Simulator

* Go to <http://localhost:8080/spm-web> to access the SPM admin panel
* Go to <http://localhost:8888/spm-simulator/> to access the SPM simulator

## Deploy SMPP Simulator

* Uncomment the **#- ./smpp-gate.war:/usr/local/tomcat/webapps/smpp-gate.war** line in _docker-compose.yml_ file
* Log in to tomcat container [**docker exec -it spm-tomcat bash**]
* Install Vim editor [**apt-get update && apt-get install -y vim**]
* Open the system property file of the spm-messenger module [**vim /usr/local/tomcat/webapps/spm-messenger/WEB-INF/classes/system.properties**]
* Change the spm-messenger module system property file's smpp.connector.mtForwardUrl value to **http://172.20.0.12:10088/spm-simulator/receive/smpp**
* Save and exit

* Replace the simulator service section in the _docker-compose.yml_ file with the following code,

simulator:
    image: williamyeh/java7
    container_name: smpp-sim
    working_dir: /usr/local/SMPPSim
    depends_on:
      - tomcat
    ports:
     - "10088:10088"
     - "2776:2776"
    expose:
     - "10088"
     - "2776"
    volumes:
      - ./SMPPSim:/usr/local/SMPPSim #SMPP Simulator
    entrypoint: ["/bin/bash", "/usr/local/SMPPSim/startsmppsim.sh"]
    networks:
      spm-net:
        ipv4_address: 172.20.0.12
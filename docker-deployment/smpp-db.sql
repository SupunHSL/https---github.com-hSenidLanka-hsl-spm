CREATE DATABASE IF NOT EXISTS `smpp_gate`;

USE `smpp_gate`;

DROP TABLE IF EXISTS `control_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `control_setting` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `mt_tps` int(11) DEFAULT NULL,
  `connection_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_i7tv17eniy9urskaxr177bwjd` (`connection_id`),
  CONSTRAINT `FK_i7tv17eniy9urskaxr177bwjd` FOREIGN KEY (`connection_id`) REFERENCES `smpp_connection` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `control_setting`
--

LOCK TABLES `control_setting` WRITE;
/*!40000 ALTER TABLE `control_setting` DISABLE KEYS */;
/*!40000 ALTER TABLE `control_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `smpp_connection`
--

DROP TABLE IF EXISTS `smpp_connection`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `smpp_connection` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_npi` varchar(5) DEFAULT NULL,
  `address_range` varchar(50) DEFAULT NULL,
  `address_ton` varchar(5) DEFAULT NULL,
  `asynchronous` tinyint(1) NOT NULL DEFAULT '1',
  `bind_mode` varchar(20) DEFAULT NULL,
  `data_coding` varchar(5) DEFAULT NULL,
  `delivery_report` varchar(2) DEFAULT NULL,
  `destination_npi` varchar(5) DEFAULT NULL,
  `destination_ton` varchar(5) DEFAULT NULL,
  `encryption` varchar(50) DEFAULT NULL,
  `ip` varchar(20) DEFAULT NULL,
  `connection_key` varchar(255) DEFAULT NULL,
  `paging` tinyint(1) NOT NULL DEFAULT '0',
  `password` varchar(50) DEFAULT NULL,
  `port` varchar(10) DEFAULT NULL,
  `receiver_timeout` int(11) DEFAULT NULL,
  `route_url` varchar(255) DEFAULT NULL,
  `service_type` varchar(50) DEFAULT NULL,
  `source_npi` varchar(5) DEFAULT NULL,
  `source_ton` varchar(5) DEFAULT NULL,
  `state` varchar(20) DEFAULT NULL,
  `system_id` varchar(50) DEFAULT NULL,
  `system_type` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_feiatqgxlrr8nhst0vht5x5fw` (`connection_key`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `smpp_connection`
--

LOCK TABLES `smpp_connection` WRITE;
/*!40000 ALTER TABLE `smpp_connection` DISABLE KEYS */;

INSERT INTO `smpp_connection` VALUES (1,'1','6633','1',1,'TRANSCEIVER','0','0','1','1','UTF-8','172.20.0.4','etisalat',0,'password','2776',10,'http://localhost:8080/quiz-rest/rest/request/process','','1','1','DISCONNECTED','smppclient1','null');

/*
INSERT INTO `smpp_connection` VALUES (1,'1','5555','1',1,'TRANSCEIVER','0','0','1','1','UTF-8','127.0.0.1','etisalat',0,'password','2776',10,'http://localhost:8080/sms-dating/mo-receiver','','1','1','DISCONNECTED','smppclient1','null'),(2,'1','5555','1',1,'TRANSCEIVER','0','0','1','1','UTF-8','127.0.0.1','hutch',0,'password','8080',10,'http://localhost:8080/sdp-connector/mo-receiver','','1','1','STOPPED','smppclient2','null'),(3,'1','1926','1',1,'TRANSCEIVER','8','0','1','1','UTF-16','127.0.0.1','airtel',0,'password','2776',0,'http://127.0.0.1:8095/customer/send','','9','5','PENDING','smppclient1','null');
*/

/*!40000 ALTER TABLE `smpp_connection` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_user`
--

DROP TABLE IF EXISTS `system_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `system_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `password` varchar(255) NOT NULL,
  `username` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_74y7xiqrvp39wycn0ron4xq4h` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_user`
--

LOCK TABLES `system_user` WRITE;
/*!40000 ALTER TABLE `system_user` DISABLE KEYS */;
INSERT INTO `system_user` VALUES (1,'$2a$10$KyNvdk/G/3naP1YYJoUsAO9h2ZSHfsK5m0DgfXS.a8SkWQr5tDDfi','admin');
/*!40000 ALTER TABLE `system_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2020-03-27 12:03:19

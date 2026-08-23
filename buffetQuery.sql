--
-- Table structure for table `branch`
--

USE buffetdatabase;
DROP TABLE IF EXISTS `branch`;
CREATE TABLE `branch` (
  `Branch_ID` int NOT NULL AUTO_INCREMENT,
  `Branch_location` varchar(100) NOT NULL,
  `Branch_Contact_No` varchar(20) DEFAULT NULL,
  `Branch_Capacity` int NOT NULL,
  PRIMARY KEY (`Branch_ID`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `branch`
--

LOCK TABLES `branch` WRITE;
INSERT INTO `branch` VALUES (1,'SM Mall of Asia','9175653888',500),(2,'SM Megamall','9178241888',400),(3,'SM North Edsa','9195543888',600);
UNLOCK TABLES;

--
-- Table structure for table `discount`
--

DROP TABLE IF EXISTS `discount`;
CREATE TABLE `discount` (
  `Discount_ID` int NOT NULL,
  `Discount_Name` varchar(50) NOT NULL,
  `Percentage` decimal(5,2) NOT NULL,
  PRIMARY KEY (`Discount_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `discount`
--

LOCK TABLES `discount` WRITE;
INSERT INTO `discount` VALUES (1,'Senior Citizen',0.20),(2,'PWD',0.20);
UNLOCK TABLES;

--
-- Table structure for table `package`
--

DROP TABLE IF EXISTS `package`;
CREATE TABLE `package` (
  `Package_ID` varchar(6) NOT NULL,
  `Package_Name` varchar(100) NOT NULL,
  `Package_Price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`Package_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `package`
--

LOCK TABLES `package` WRITE;
INSERT INTO `package` VALUES ('WKD068','Weekend',1299.00),('WKY067','Weekday',1199.00);
UNLOCK TABLES;

--
-- Table structure for table `payment`
--

DROP TABLE IF EXISTS `payment`;
CREATE TABLE `payment` (
  `Booking_Reference_No` int NOT NULL AUTO_INCREMENT,
  `Status` varchar(20) DEFAULT 'Unpaid',
  `Method` varchar(50) DEFAULT NULL,
  `Total_Amount` decimal(10,2) NOT NULL,
  PRIMARY KEY (`Booking_Reference_No`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `payment`
--

LOCK TABLES `payment` WRITE;
INSERT INTO `payment` VALUES (4,'Unpaid',NULL,14388.00),(5,'Unpaid','Cash',28776.00),(6,'unpaid','Gcash',28776.00),(7,'Paid','Cash',1199.00);
UNLOCK TABLES;

--
-- Table structure for table `promo`
--

DROP TABLE IF EXISTS `promo`;
CREATE TABLE `promo` (
  `Promo_ID` varchar(4) NOT NULL,
  `Promo_Name` varchar(50) NOT NULL,
  `Percentage` decimal(5,2) NOT NULL,
  PRIMARY KEY (`Promo_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `promo`
--

LOCK TABLES `promo` WRITE;
INSERT INTO `promo` VALUES ('P000','N/A',0.00),('P001','Birthday',1.00),('P002','Anniversary',0.50),('P003','Graduation',0.50);
UNLOCK TABLES;

--
-- Table structure for table `reservation`
--

DROP TABLE IF EXISTS `reservation`;

CREATE TABLE `reservation` (
  `Booking_Reference_No` int NOT NULL AUTO_INCREMENT,
  `Date_Added` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `Date` date NOT NULL,
  `Time` time NOT NULL,
  `Pax` int NOT NULL,
  `Customer_Note` text,
  `Status` varchar(20) DEFAULT 'Pending',
  `Last_Name` varchar(50) NOT NULL,
  `First_Name` varchar(50) NOT NULL,
  `Middle_Name` varchar(50) DEFAULT NULL,
  `Suffix` varchar(20) DEFAULT NULL,
  `Email` varchar(50) DEFAULT NULL,
  `Contact_No` varchar(12) NOT NULL,
  `Discount_ID` int DEFAULT NULL,
  `Branch_ID` int NOT NULL,
  `Package_ID` varchar(6) NOT NULL,
  `Promo_ID` varchar(4) DEFAULT NULL,
  PRIMARY KEY (`Booking_Reference_No`),
  KEY `Branch_ID` (`Branch_ID`),
  KEY `Discount_ID` (`Discount_ID`),
  KEY `Package_ID` (`Package_ID`) /*!80000 INVISIBLE */,
  KEY `Promo_ID` (`Promo_ID`),
  CONSTRAINT `reservation_ibfk_1` FOREIGN KEY (`Branch_ID`) REFERENCES `branch` (`Branch_ID`) ON DELETE RESTRICT,
  CONSTRAINT `reservation_ibfk_2` FOREIGN KEY (`Package_ID`) REFERENCES `package` (`Package_ID`),
  CONSTRAINT `reservation_ibfk_3` FOREIGN KEY (`Promo_ID`) REFERENCES `promo` (`Promo_ID`),
  CONSTRAINT `reservation_ibfk_5` FOREIGN KEY (`Discount_ID`) REFERENCES `discount` (`Discount_ID`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- Dumping data for table `reservation`


LOCK TABLES `reservation` WRITE;
/*!40000 ALTER TABLE `reservation` DISABLE KEYS */;
INSERT INTO `reservation` VALUES (1,'2026-06-26 18:05:55','2026-06-25','16:38:06',12,NULL,'Pending','hjf','avc',NULL,NULL,NULL,'09876542345',NULL,1,'WKD068',NULL),(2,'2026-06-26 18:05:55','2026-06-26','17:57:48',24,NULL,'Pending','arcilla','rachel',NULL,NULL,NULL,'09876541234',NULL,1,'WKD068',NULL),(3,'2026-06-26 18:13:26','2026-03-09','12:45:00',24,NULL,'Confirmed','Arcilla','Rachel Anne',NULL,NULL,'rch@gmail.com','09765431234',NULL,2,'WKD068',NULL),(4,'2026-06-26 18:57:11','2026-09-03','12:00:00',12,NULL,'Pending','Arcilla','Rachel',NULL,NULL,'rchl@gmail.com','09876541234',NULL,1,'WKY067',NULL),(5,'2026-06-26 19:11:55','2026-09-08','12:00:00',24,NULL,'Pending','Salonga','Donita',NULL,NULL,'donits@gmail.com','09876541234',NULL,1,'WKY067',NULL),(6,'2026-06-26 19:16:27','2025-09-09','11:00:00',24,NULL,'Pending','Garica','Cristine',NULL,NULL,NULL,'09987364234',NULL,3,'WKY067',NULL),(7,'2026-06-26 19:21:23','2026-09-09','12:00:00',1,NULL,'Pending','a','a','a','a','a','09876543211',NULL,1,'WKY067',NULL);
/*!40000 ALTER TABLE `reservation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_user`
--

DROP TABLE IF EXISTS `system_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_user` (
  `User_ID` int NOT NULL AUTO_INCREMENT,
  `Username` varchar(50) NOT NULL,
  `Password` varchar(50) NOT NULL,
  `Role` varchar(20) DEFAULT 'Admin',
  PRIMARY KEY (`User_ID`),
  UNIQUE KEY `Username` (`Username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


--
-- Dumping data for table `system_user`
--

LOCK TABLES `system_user` WRITE;
/*!40000 ALTER TABLE `system_user` DISABLE KEYS */;
INSERT INTO `system_user` VALUES (1,'admin','admin123','Admin');
/*!40000 ALTER TABLE `system_user` ENABLE KEYS */;
UNLOCK TABLES;

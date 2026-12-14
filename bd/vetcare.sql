CREATE DATABASE  IF NOT EXISTS `vetcare` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `vetcare`;
-- MySQL dump 10.13  Distrib 8.0.32, for Win64 (x86_64)
--
-- Host: localhost    Database: vetcare
-- ------------------------------------------------------
-- Server version	8.0.32

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id_categoria` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_categoria`),
  UNIQUE KEY `nombre` (`nombre`),
  CONSTRAINT `chk_categorias_estado` CHECK ((`estado` in (_utf8mb4'Activo',_utf8mb4'Inactivo')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,'Consultas','Valoración y revisión veterinaria','Activo'),(2,'Medicina preventiva','Vacunación y desparasitación','Activo'),(3,'Cuidado especializado','Servicios y procedimientos especializados','Activo'),(4,'Accesorios','Productos, juguetes y accesorios para el cuidado de las mascotas','Activo');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `citas`
--

DROP TABLE IF EXISTS `citas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `citas` (
  `id_cita` int NOT NULL AUTO_INCREMENT,
  `codigo_cita` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_mascota` int NOT NULL,
  `id_veterinario` int NOT NULL,
  `fecha_cita` date NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `estado` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pendiente',
  `fecha_solicitud` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_cita`),
  UNIQUE KEY `codigo_cita` (`codigo_cita`),
  KEY `fk_citas_mascota` (`id_mascota`),
  KEY `idx_citas_fecha_estado` (`fecha_cita`,`estado`),
  KEY `idx_citas_vet_fecha` (`id_veterinario`,`fecha_cita`),
  CONSTRAINT `fk_citas_mascota` FOREIGN KEY (`id_mascota`) REFERENCES `mascotas` (`id_mascota`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_citas_veterinario` FOREIGN KEY (`id_veterinario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_citas_estado` CHECK ((`estado` in (_utf8mb4'Pendiente',_utf8mb4'Confirmada',_utf8mb4'En proceso',_utf8mb4'Finalizada',_utf8mb4'Cancelada',_utf8mb4'Rechazada'))),
  CONSTRAINT `chk_citas_horas` CHECK ((`hora_fin` > `hora_inicio`)),
  CONSTRAINT `chk_citas_total` CHECK ((`total` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `citas`
--

LOCK TABLES `citas` WRITE;
/*!40000 ALTER TABLE `citas` DISABLE KEYS */;
INSERT INTO `citas` VALUES (1,'VET-2026-00001',1,2,'2026-11-02','09:00:00','09:30:00',15000.00,'Finalizada','2026-10-30 10:00:00'),(2,'VET-2026-00002',2,2,'2026-11-04','09:00:00','09:45:00',25000.00,'Finalizada','2026-11-03 08:00:00'),(3,'VET-2026-00003',3,3,'2026-11-05','10:00:00','10:30:00',15000.00,'Confirmada','2026-11-02 11:00:00'),(4,'VET-2026-00004',4,2,'2026-11-03','11:00:00','11:20:00',8000.00,'Finalizada','2026-11-01 09:00:00'),(5,'VET-2026-00005',1,3,'2026-11-06','09:00:00','09:15:00',10000.00,'Cancelada','2026-11-02 14:00:00'),(6,'VET-2026-00006',2,2,'2026-11-06','10:00:00','10:20:00',8000.00,'Rechazada','2026-11-02 15:00:00'),(7,'VET-2026-00007',3,3,'2026-11-09','11:00:00','12:00:00',25000.00,'Pendiente','2026-11-03 09:00:00'),(8,'VET-2026-00008',5,2,'2026-12-10','08:00:00','09:00:00',12000.00,'Cancelada','2026-12-09 16:52:41'),(9,'VET-2026-00009',6,2,'2026-12-11','09:30:00','09:50:00',9000.00,'Rechazada','2026-12-10 16:02:31'),(10,'VET-2026-00010',5,3,'2026-12-10','09:30:00','09:50:00',8000.00,'Cancelada','2026-12-10 21:18:14'),(11,'VET-2026-00011',2,3,'2026-12-15','11:00:00','12:00:00',25000.00,'Confirmada','2026-12-12 20:38:56'),(12,'VET-2026-00012',4,3,'2026-12-14','09:00:00','09:20:00',9000.00,'Cancelada','2026-12-12 21:14:58'),(13,'VET-2026-00013',4,8,'2026-12-14','08:00:00','08:30:00',15000.00,'En proceso','2026-12-12 23:25:39');
/*!40000 ALTER TABLE `citas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_cita`
--

DROP TABLE IF EXISTS `detalle_cita`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_cita` (
  `id_detalle` int NOT NULL AUTO_INCREMENT,
  `id_cita` int NOT NULL,
  `id_servicio` int NOT NULL,
  `cantidad` int NOT NULL DEFAULT '1',
  `precio_unitario` decimal(10,2) NOT NULL,
  `duracion_minutos` int NOT NULL,
  PRIMARY KEY (`id_detalle`),
  UNIQUE KEY `uq_detalle_cita_servicio` (`id_cita`,`id_servicio`),
  KEY `fk_detalle_servicio` (`id_servicio`),
  CONSTRAINT `fk_detalle_cita` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_detalle_servicio` FOREIGN KEY (`id_servicio`) REFERENCES `servicios` (`id_servicio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_detalle_cantidad` CHECK ((`cantidad` > 0)),
  CONSTRAINT `chk_detalle_duracion` CHECK ((`duracion_minutos` > 0)),
  CONSTRAINT `chk_detalle_precio` CHECK ((`precio_unitario` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_cita`
--

LOCK TABLES `detalle_cita` WRITE;
/*!40000 ALTER TABLE `detalle_cita` DISABLE KEYS */;
INSERT INTO `detalle_cita` VALUES (1,1,1,1,15000.00,30),(2,2,1,1,15000.00,30),(3,2,2,1,10000.00,15),(4,3,1,1,15000.00,30),(5,4,3,1,8000.00,20),(6,5,2,1,10000.00,15),(7,6,3,1,8000.00,20),(8,7,4,1,25000.00,60),(9,8,6,1,12000.00,60),(11,10,3,1,8000.00,20),(12,9,5,1,9000.00,20),(13,11,4,1,25000.00,60),(14,12,5,1,9000.00,20),(15,13,1,1,15000.00,30);
/*!40000 ALTER TABLE `detalle_cita` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `disponibilidad`
--

DROP TABLE IF EXISTS `disponibilidad`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `disponibilidad` (
  `id_disponibilidad` int NOT NULL AUTO_INCREMENT,
  `id_veterinario` int NOT NULL,
  `dia_semana` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `estado` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_disponibilidad`),
  UNIQUE KEY `uq_disponibilidad_vet_dia` (`id_veterinario`,`dia_semana`),
  CONSTRAINT `fk_disponibilidad_vet` FOREIGN KEY (`id_veterinario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_disponibilidad_dia` CHECK ((`dia_semana` in (_utf8mb4'Lunes',_utf8mb4'Martes',_utf8mb4'Miercoles',_utf8mb4'Jueves',_utf8mb4'Viernes',_utf8mb4'Sabado',_utf8mb4'Domingo'))),
  CONSTRAINT `chk_disponibilidad_estado` CHECK ((`estado` in (_utf8mb4'Activo',_utf8mb4'Inactivo'))),
  CONSTRAINT `chk_disponibilidad_horas` CHECK ((`hora_fin` > `hora_inicio`))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `disponibilidad`
--

LOCK TABLES `disponibilidad` WRITE;
/*!40000 ALTER TABLE `disponibilidad` DISABLE KEYS */;
INSERT INTO `disponibilidad` VALUES (1,2,'Lunes','08:00:00','17:00:00','Activo'),(2,2,'Martes','08:00:00','17:00:00','Activo'),(3,2,'Miercoles','08:00:00','17:00:00','Activo'),(4,2,'Jueves','08:00:00','17:00:00','Activo'),(5,2,'Viernes','08:00:00','17:00:00','Activo'),(6,3,'Lunes','09:00:00','16:00:00','Activo'),(7,3,'Martes','09:00:00','16:00:00','Activo'),(8,3,'Miercoles','09:00:00','16:00:00','Activo'),(9,3,'Jueves','09:00:00','16:00:00','Activo'),(10,3,'Viernes','09:00:00','16:00:00','Activo'),(11,8,'Lunes','08:00:00','17:00:00','Activo'),(12,8,'Martes','09:00:00','17:00:00','Activo');
/*!40000 ALTER TABLE `disponibilidad` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_acciones`
--

DROP TABLE IF EXISTS `historial_acciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_acciones` (
  `id_historial` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  `tipo_accion` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_accion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_historial`),
  KEY `fk_historial_usuario` (`id_usuario`),
  KEY `idx_historial_fecha` (`fecha_accion`),
  CONSTRAINT `fk_historial_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_acciones`
--

LOCK TABLES `historial_acciones` WRITE;
/*!40000 ALTER TABLE `historial_acciones` DISABLE KEYS */;
INSERT INTO `historial_acciones` VALUES (1,4,'CREAR_CITA','Se solicitó la cita VET-2026-00002.','2026-11-03 17:03:42'),(2,2,'FINALIZAR_CITA','Se finalizó la cita VET-2026-00001.','2026-11-03 17:03:42'),(3,3,'CONFIRMAR_CITA','Se confirmó la cita VET-2026-00003.','2026-11-03 17:03:42'),(4,1,'DESACTIVAR_USUARIO','El administrador cambió el estado del usuario Ana Solís a Inactivo.','2026-12-12 19:03:24'),(5,1,'ACTIVAR_USUARIO','El administrador cambió el estado del usuario Ana Solís a Activo.','2026-12-12 19:03:43'),(6,1,'DESACTIVAR_USUARIO','El administrador cambió el estado del usuario Dr. Carlos Vargas a Inactivo.','2026-12-12 19:04:07'),(7,1,'ACTIVAR_USUARIO','El administrador cambió el estado del usuario Dr. Carlos Vargas a Activo.','2026-12-12 19:04:24'),(8,3,'CONFIRMAR_CITA','El veterinario confirmo la cita con ID 11.','2026-12-12 20:41:56'),(9,7,'DESACTIVAR_MASCOTA','El cliente desactivo a su mascota con ID 6.','2026-12-12 21:02:54'),(10,7,'ACTIVAR_MASCOTA','El cliente activo nuevamente a su mascota con ID 6.','2026-12-12 21:02:59'),(11,6,'CREAR_CITA','El cliente solicito una nueva cita con ID 12.','2026-12-12 21:14:58'),(12,6,'CREAR_CITA','El cliente solicito una nueva cita con ID 13.','2026-12-12 23:25:39'),(13,8,'CONFIRMAR_CITA','El veterinario confirmo la cita con ID 13.','2026-12-12 23:55:41'),(14,8,'INICIAR_ATENCION','El veterinario inicio la atención de la cita con ID 13.','2026-12-13 00:08:04'),(15,6,'CANCELAR_CITA','El cliente cancelo la cita con ID 12.','2026-12-13 00:25:33');
/*!40000 ALTER TABLE `historial_acciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mascotas`
--

DROP TABLE IF EXISTS `mascotas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mascotas` (
  `id_mascota` int NOT NULL AUTO_INCREMENT,
  `id_cliente` int NOT NULL,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `especie` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `raza` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `sexo` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `peso` decimal(6,2) DEFAULT NULL,
  `observaciones` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_mascota`),
  KEY `fk_mascotas_cliente` (`id_cliente`),
  CONSTRAINT `fk_mascotas_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_mascotas_estado` CHECK ((`estado` in (_utf8mb4'Activo',_utf8mb4'Inactivo'))),
  CONSTRAINT `chk_mascotas_peso` CHECK (((`peso` is null) or (`peso` > 0))),
  CONSTRAINT `chk_mascotas_sexo` CHECK (((`sexo` is null) or (`sexo` in (_utf8mb4'Macho',_utf8mb4'Hembra',_utf8mb4'No especificado'))))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mascotas`
--

LOCK TABLES `mascotas` WRITE;
/*!40000 ALTER TABLE `mascotas` DISABLE KEYS */;
INSERT INTO `mascotas` VALUES (1,4,'Muda','Perro','Criolla','2021-04-10','Hembra',12.50,'Mascota de María','Activo'),(2,4,'Milo','Gato','Doméstico','2022-06-15','Macho',4.20,'Gato tranquilo','Activo'),(3,5,'Rocky','Perro','Labrador','2020-02-20','Macho',28.00,'Requiere control de peso','Activo'),(4,6,'Luna','Gato','Siamés','2023-01-12','Hembra',3.80,'Sin observaciones','Activo'),(5,7,'Luna Maria','Perro','Labrador','2026-12-06','Hembra',13.50,'Mascota Prueba','Activo'),(6,7,'Perla','Perro','Chihuahua','2026-12-08','Hembra',5.00,NULL,'Activo');
/*!40000 ALTER TABLE `mascotas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notas_veterinarias`
--

DROP TABLE IF EXISTS `notas_veterinarias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notas_veterinarias` (
  `id_nota` int NOT NULL AUTO_INCREMENT,
  `id_cita` int NOT NULL,
  `id_veterinario` int NOT NULL,
  `motivo_consulta` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `diagnostico` text COLLATE utf8mb4_unicode_ci,
  `tratamiento` text COLLATE utf8mb4_unicode_ci,
  `observaciones` text COLLATE utf8mb4_unicode_ci,
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_nota`),
  UNIQUE KEY `id_cita` (`id_cita`),
  KEY `fk_notas_vet` (`id_veterinario`),
  CONSTRAINT `fk_notas_cita` FOREIGN KEY (`id_cita`) REFERENCES `citas` (`id_cita`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_notas_vet` FOREIGN KEY (`id_veterinario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notas_veterinarias`
--

LOCK TABLES `notas_veterinarias` WRITE;
/*!40000 ALTER TABLE `notas_veterinarias` DISABLE KEYS */;
INSERT INTO `notas_veterinarias` VALUES (1,1,2,'Revisión general','Estado general estable','No requiere tratamiento adicional','Se recomienda control periódico.','2026-11-03 17:03:42'),(2,4,2,'La perrita se mostraba con bajo peso','Presentaba problemas de parasitos','Pastillas de desparasitantes','Cuidar la alimentacion de la perrita','2026-12-12 13:33:15'),(3,2,2,'Mostraba perdida de peso','Presentaba problemas de parasitos','Pastilla desparasitante','Vigilar la alimentacion','2026-12-12 13:47:34');
/*!40000 ALTER TABLE `notas_veterinarias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificaciones`
--

DROP TABLE IF EXISTS `notificaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificaciones` (
  `id_notificacion` int NOT NULL AUTO_INCREMENT,
  `id_usuario` int NOT NULL,
  `titulo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mensaje` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `leida` tinyint(1) NOT NULL DEFAULT '0',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_notificacion`),
  KEY `fk_notificaciones_usuario` (`id_usuario`),
  CONSTRAINT `fk_notificaciones_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificaciones`
--

LOCK TABLES `notificaciones` WRITE;
/*!40000 ALTER TABLE `notificaciones` DISABLE KEYS */;
INSERT INTO `notificaciones` VALUES (1,4,'Cita finalizada','La cita VET-2026-00001 ha sido finalizada.',1,'2026-11-03 17:03:42'),(2,4,'Solicitud recibida','La cita VET-2026-00002 se encuentra pendiente.',0,'2026-11-03 17:03:42'),(3,5,'Cita confirmada','La cita VET-2026-00003 ha sido confirmada.',0,'2026-11-03 17:03:42'),(4,6,'Atención en proceso','La cita VET-2026-00004 se encuentra en proceso.',0,'2026-11-03 17:03:42'),(5,6,'Cita confirmada','Su cita ha sido confirmada por el veterinario.',1,'2026-12-12 23:55:41'),(6,3,'Cita cancelada','Un cliente ha cancelado una cita. Revise su agenda para consultar los cambios.',0,'2026-12-13 00:25:33');
/*!40000 ALTER TABLE `notificaciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'Administrador','Administra usuarios, servicios, citas y reportes'),(2,'Colaborador','Veterinario que administra su agenda y atiende mascotas'),(3,'Cliente','Propietario que registra mascotas y solicita citas');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `servicios`
--

DROP TABLE IF EXISTS `servicios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `servicios` (
  `id_servicio` int NOT NULL AUTO_INCREMENT,
  `id_categoria` int NOT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `duracion_minutos` int NOT NULL,
  `imagen` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_servicio`),
  KEY `fk_servicios_categorias` (`id_categoria`),
  CONSTRAINT `fk_servicios_categorias` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_servicios_duracion` CHECK ((`duracion_minutos` > 0)),
  CONSTRAINT `chk_servicios_estado` CHECK ((`estado` in (_utf8mb4'Activo',_utf8mb4'Inactivo'))),
  CONSTRAINT `chk_servicios_precio` CHECK ((`precio` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `servicios`
--

LOCK TABLES `servicios` WRITE;
/*!40000 ALTER TABLE `servicios` DISABLE KEYS */;
INSERT INTO `servicios` VALUES (1,1,'Consulta general','Valoración general de la salud de la mascota',15000.00,30,'consulta.jpg','Activo'),(2,2,'Vacunación','Aplicación de vacuna según valoración veterinaria',10000.00,15,'vacunacion.jpg','Activo'),(3,2,'Desparasitación','Servicio de desparasitación para mascotas',8000.00,20,'desparasitacion.jpg','Activo'),(4,3,'Limpieza dental','Limpieza y revisión de la salud dental',25000.00,60,'limpieza_dental.jpg','Activo'),(5,1,'Control de seguimiento','Revisión posterior a una consulta o tratamiento',9000.00,20,'seguimiento.jpg','Activo'),(6,3,'Baño para perros','Baño completo para perros que incluye limpieza, secado y cepillado del pelaje.',12000.00,60,'','Activo');
/*!40000 ALTER TABLE `servicios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `id_rol` int NOT NULL,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `identificacion` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `correo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contrasena` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Activo',
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `identificacion` (`identificacion`),
  UNIQUE KEY `correo` (`correo`),
  KEY `fk_usuarios_roles` (`id_rol`),
  CONSTRAINT `fk_usuarios_roles` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id_rol`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_usuarios_estado` CHECK ((`estado` in (_utf8mb4'Activo',_utf8mb4'Inactivo')))
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,1,'Administradora VetCare','101110111','admin@vetcare.com','8888-1000','$2a$10$zpwPZE9XAyZxXFNr0Kqf0..2p6rdhhK0LWJp5KNneJJuKHfJ4qtoC','Activo','2026-11-03 17:03:42'),(2,2,'Dra. Laura Rojas','202220222','laura.rojas@vetcare.com','8888-2000','$2a$10$708lCjox6AJxZ03P1AfQ.ONUVjfMz1.BH84KKeu9dRa2BdTT6H0s6','Activo','2026-11-03 17:03:42'),(3,2,'Dr. Carlos Vargas','303330333','carlos.vargas@vetcare.com','8888-3001','$2a$10$DU7qHbvSCtPDozK/DHzIkOoOLx8zmbP4VjBzF0FV22eQmbZbbLtKS','Activo','2026-11-03 17:03:42'),(4,3,'María Fernández','404440444','maria.fernandez@email.com','8888-4000','$2a$10$oV35ZoZTbJTrv22UysAFZ.ydLgMvryQaGinclQn/lh0Z9IYRzT5PG','Activo','2026-11-03 17:03:42'),(5,3,'José Méndez','505550555','jose.mendez@email.com','8888-5000','$2a$10$uFGxxZmRyRu2RELjiEai.OK1mYx8SW9Ia0Q6NzuNjGgBUuKQ5jpaK','Activo','2026-11-03 17:03:42'),(6,3,'Ana Solís','606660666','ana.solis@email.com','8888-6000','$2a$10$DKxHdB0fiRrIewXWcFueR.R4yNCWZthS/Hq7Ej1XsrA3MG5w4aBjS','Activo','2026-11-03 17:03:42'),(7,3,'Raquel Jara','115970169','raquel.jara@email.com','8766-2440','$2a$10$621R89BhEoNSiE8eVchBzu3oBpmPSi8dqaWxMq71uFEPHnfTJ1/6i','Activo','2026-11-21 18:48:38'),(8,2,'Pamela Mendez','1442556315','pamela.mendez@vetcare.com','83552636','$2a$10$pfD.UzHCXQDDQIE1CipGQOeL3E2upk519uO8q3nDKUgoKhlhLwfRu','Activo','2026-12-12 16:34:39');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vw_servicios_mas_solicitados`
--

DROP TABLE IF EXISTS `vw_servicios_mas_solicitados`;
/*!50001 DROP VIEW IF EXISTS `vw_servicios_mas_solicitados`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_servicios_mas_solicitados` AS SELECT 
 1 AS `id_servicio`,
 1 AS `servicio`,
 1 AS `cantidad_solicitada`,
 1 AS `cantidad_citas`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping routines for database 'vetcare'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_modificar_cita` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_modificar_cita`(
    IN p_id_cita INT,
    IN p_id_cliente INT,
    IN p_id_mascota INT,
    IN p_id_veterinario INT,
    IN p_fecha DATE,
    IN p_hora_inicio TIME,
    IN p_servicios JSON
)
BEGIN
    DECLARE v_dia VARCHAR(10);
    DECLARE v_id_disponibilidad INT;
    DECLARE v_hora_fin TIME;
    DECLARE v_duracion INT DEFAULT 0;
    DECLARE v_total DECIMAL(10,2) DEFAULT 0;
    DECLARE v_cantidad_json INT DEFAULT 0;
    DECLARE v_cantidad_valida INT DEFAULT 0;
    DECLARE v_cantidad_distinta INT DEFAULT 0;
    DECLARE v_existe INT DEFAULT 0;
    DECLARE v_estado VARCHAR(20);
    DECLARE v_codigo VARCHAR(50);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- VERIFICAR QUE LA CITA PERTENEZCA AL CLIENTE
    SELECT COUNT(*) INTO v_existe
    FROM citas c
    INNER JOIN mascotas m ON c.id_mascota = m.id_mascota
    WHERE c.id_cita = p_id_cita
      AND m.id_cliente = p_id_cliente;

    IF v_existe = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La cita no existe o no pertenece al cliente.';
    END IF;

    -- BLOQUEAR LA CITA Y VERIFICAR SU ESTADO
    SELECT estado, codigo_cita
    INTO v_estado, v_codigo
    FROM citas
    WHERE id_cita = p_id_cita
    FOR UPDATE;

    IF v_estado <> 'Pendiente' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La cita ya no se puede modificar.';
    END IF;

    -- VERIFICAR QUE LA MASCOTA PERTENEZCA AL CLIENTE
    IF NOT EXISTS (
        SELECT 1 FROM mascotas
        WHERE id_mascota = p_id_mascota
          AND id_cliente = p_id_cliente
          AND estado = 'Activo'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La mascota no existe o no pertenece al cliente.';
    END IF;

    -- VERIFICAR QUE EL VETERINARIO ESTE ACTIVO
    IF NOT EXISTS (
        SELECT 1
        FROM usuarios u
        INNER JOIN roles r ON r.id_rol = u.id_rol
        WHERE u.id_usuario = p_id_veterinario
          AND r.nombre = 'Colaborador'
          AND u.estado = 'Activo'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El veterinario no existe o no está activo.';
    END IF;

    IF p_fecha < CURDATE() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede seleccionar una fecha pasada.';
    END IF;

    -- IDENTIFICAR EL DIA DE LA SEMANA
    SET v_dia = CASE DAYOFWEEK(p_fecha)
        WHEN 1 THEN 'Domingo'
        WHEN 2 THEN 'Lunes'
        WHEN 3 THEN 'Martes'
        WHEN 4 THEN 'Miercoles'
        WHEN 5 THEN 'Jueves'
        WHEN 6 THEN 'Viernes'
        WHEN 7 THEN 'Sabado'
    END;

    -- VERIFICAR LA DISPONIBILIDAD DEL VETERINARIO
    SELECT COUNT(*) INTO v_existe
    FROM disponibilidad
    WHERE id_veterinario = p_id_veterinario
      AND dia_semana = v_dia
      AND estado = 'Activo';

    IF v_existe = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El veterinario no tiene horario disponible ese día.';
    END IF;

    -- BLOQUEAR EL HORARIO DEL VETERINARIO
    SELECT id_disponibilidad
    INTO v_id_disponibilidad
    FROM disponibilidad
    WHERE id_veterinario = p_id_veterinario
      AND dia_semana = v_dia
      AND estado = 'Activo'
    FOR UPDATE;

    -- VALIDAR EL ARREGLO JSON
    IF p_servicios IS NULL
       OR JSON_TYPE(p_servicios) <> 'ARRAY'
       OR JSON_LENGTH(p_servicios) = 0 THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Debe seleccionar al menos un servicio.';
    END IF;

    SELECT COUNT(*) INTO v_cantidad_json
    FROM JSON_TABLE(p_servicios, '$[*]' COLUMNS(
        id_servicio INT PATH '$.id_servicio',
        cantidad INT PATH '$.cantidad'
    )) AS jt;

    -- CALCULAR DURACION Y TOTAL
    SELECT
        COUNT(*),
        COUNT(DISTINCT jt.id_servicio),
        COALESCE(SUM(s.duracion_minutos * jt.cantidad), 0),
        COALESCE(SUM(s.precio * jt.cantidad), 0)
    INTO
        v_cantidad_valida,
        v_cantidad_distinta,
        v_duracion,
        v_total
    FROM JSON_TABLE(p_servicios, '$[*]' COLUMNS(
        id_servicio INT PATH '$.id_servicio',
        cantidad INT PATH '$.cantidad'
    )) AS jt
    INNER JOIN servicios s
        ON s.id_servicio = jt.id_servicio
    WHERE s.estado = 'Activo'
      AND jt.cantidad > 0;

    IF v_cantidad_valida <> v_cantidad_json
       OR v_cantidad_distinta <> v_cantidad_json THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Hay servicios inexistentes, inactivos, repetidos o cantidades inválidas.';
    END IF;

    -- CALCULAR LA HORA FINAL
    SET v_hora_fin = ADDTIME(
        p_hora_inicio,
        SEC_TO_TIME(v_duracion * 60)
    );

    -- VERIFICAR QUE LA CITA QUEPA EN EL HORARIO LABORAL
    IF NOT EXISTS (
        SELECT 1
        FROM disponibilidad
        WHERE id_disponibilidad = v_id_disponibilidad
          AND p_hora_inicio >= hora_inicio
          AND v_hora_fin <= hora_fin
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La cita queda fuera del horario del veterinario.';
    END IF;

    -- VERIFICAR CRUCES CON OTRAS CITAS
    -- SE EXCLUYE LA PROPIA CITA QUE SE ESTA MODIFICANDO
    IF EXISTS (
        SELECT 1
        FROM citas
        WHERE id_veterinario = p_id_veterinario
          AND fecha_cita = p_fecha
          AND estado IN ('Pendiente', 'Confirmada', 'En proceso')
          AND id_cita <> p_id_cita
          AND p_hora_inicio < hora_fin
          AND v_hora_fin > hora_inicio
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El horario seleccionado ya está reservado.';
    END IF;

    -- ACTUALIZAR LOS DATOS DE LA CITA
    UPDATE citas
    SET id_mascota = p_id_mascota,
        id_veterinario = p_id_veterinario,
        fecha_cita = p_fecha,
        hora_inicio = p_hora_inicio,
        hora_fin = v_hora_fin,
        total = v_total
    WHERE id_cita = p_id_cita
      AND estado = 'Pendiente';

    -- ELIMINAR LOS SERVICIOS ANTERIORES
    DELETE FROM detalle_cita
    WHERE id_cita = p_id_cita;

    -- REGISTRAR LOS NUEVOS SERVICIOS
    INSERT INTO detalle_cita
        (id_cita, id_servicio, cantidad,
         precio_unitario, duracion_minutos)
    SELECT
        p_id_cita,
        s.id_servicio,
        jt.cantidad,
        s.precio,
        s.duracion_minutos
    FROM JSON_TABLE(p_servicios, '$[*]' COLUMNS(
        id_servicio INT PATH '$.id_servicio',
        cantidad INT PATH '$.cantidad'
    )) AS jt
    INNER JOIN servicios s
        ON s.id_servicio = jt.id_servicio;

    COMMIT;

    -- DEVOLVER LOS DATOS ACTUALIZADOS
    SELECT
        p_id_cita AS id_cita,
        v_codigo AS codigo_cita,
        v_hora_fin AS hora_fin,
        v_total AS total,
        'Pendiente' AS estado;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_registrar_cita` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_registrar_cita`(
  IN p_id_mascota INT,
  IN p_id_veterinario INT,
  IN p_fecha DATE,
  IN p_hora_inicio TIME,
  IN p_servicios JSON
)
BEGIN
  DECLARE v_dia VARCHAR(10);
  DECLARE v_id_disponibilidad INT;
  DECLARE v_hora_fin TIME;
  DECLARE v_duracion INT DEFAULT 0;
  DECLARE v_total DECIMAL(10,2) DEFAULT 0;
  DECLARE v_cantidad_json INT DEFAULT 0;
  DECLARE v_cantidad_valida INT DEFAULT 0;
  DECLARE v_id_cita INT;
  DECLARE v_codigo VARCHAR(50);

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  START TRANSACTION;

  IF NOT EXISTS (
    SELECT 1 FROM mascotas
    WHERE id_mascota=p_id_mascota AND estado='Activo'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='La mascota no existe o está inactiva.';
  END IF;

  IF NOT EXISTS (
    SELECT 1
    FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol
    WHERE u.id_usuario=p_id_veterinario
      AND r.nombre='Colaborador' AND u.estado='Activo'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='El veterinario no existe, no está activo o no es colaborador.';
  END IF;

  SET v_dia = CASE DAYOFWEEK(p_fecha)
    WHEN 1 THEN 'Domingo'
    WHEN 2 THEN 'Lunes'
    WHEN 3 THEN 'Martes'
    WHEN 4 THEN 'Miercoles'
    WHEN 5 THEN 'Jueves'
    WHEN 6 THEN 'Viernes'
    WHEN 7 THEN 'Sabado'
  END;

  SELECT COUNT(*) INTO v_cantidad_valida
  FROM disponibilidad
  WHERE id_veterinario=p_id_veterinario
    AND dia_semana=v_dia AND estado='Activo';

  IF v_cantidad_valida=0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='El veterinario no tiene horario disponible ese día.';
  END IF;

  SELECT id_disponibilidad INTO v_id_disponibilidad
  FROM disponibilidad
  WHERE id_veterinario=p_id_veterinario
    AND dia_semana=v_dia AND estado='Activo'
  FOR UPDATE;

  IF p_servicios IS NULL OR JSON_TYPE(p_servicios)<>'ARRAY'
     OR JSON_LENGTH(p_servicios)=0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='Debe seleccionar al menos un servicio.';
  END IF;

  SELECT COUNT(*) INTO v_cantidad_json
  FROM JSON_TABLE(p_servicios,'$[*]' COLUMNS(
    id_servicio INT PATH '$.id_servicio',
    cantidad INT PATH '$.cantidad'
  )) AS jt;

  SELECT COUNT(*),
         COALESCE(SUM(s.duracion_minutos*jt.cantidad),0),
         COALESCE(SUM(s.precio*jt.cantidad),0)
    INTO v_cantidad_valida,v_duracion,v_total
  FROM JSON_TABLE(p_servicios,'$[*]' COLUMNS(
    id_servicio INT PATH '$.id_servicio',
    cantidad INT PATH '$.cantidad'
  )) AS jt
  JOIN servicios s ON s.id_servicio=jt.id_servicio
  WHERE s.estado='Activo' AND jt.cantidad>0;

  IF v_cantidad_valida<>v_cantidad_json THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='Hay servicios inexistentes, inactivos o cantidades inválidas.';
  END IF;

  SET v_hora_fin=ADDTIME(p_hora_inicio,SEC_TO_TIME(v_duracion*60));

  IF NOT EXISTS (
    SELECT 1 FROM disponibilidad
    WHERE id_disponibilidad=v_id_disponibilidad
      AND p_hora_inicio>=hora_inicio AND v_hora_fin<=hora_fin
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='La cita queda fuera del horario del veterinario.';
  END IF;

  IF EXISTS (
    SELECT 1 FROM citas
    WHERE id_veterinario=p_id_veterinario
      AND fecha_cita=p_fecha
      AND estado IN ('Pendiente','Confirmada','En proceso')
      AND p_hora_inicio<hora_fin AND v_hora_fin>hora_inicio
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT='El horario seleccionado ya está reservado.';
  END IF;

  -- Código temporal para obtener el ID autogenerado y formar VET-AAAA-00001.
  SET v_codigo=CONCAT('TMP-',UUID());
  INSERT INTO citas
    (codigo_cita,id_mascota,id_veterinario,fecha_cita,hora_inicio,hora_fin,total,estado)
  VALUES
    (v_codigo,p_id_mascota,p_id_veterinario,p_fecha,p_hora_inicio,v_hora_fin,v_total,'Pendiente');

  SET v_id_cita=LAST_INSERT_ID();
  SET v_codigo=CONCAT('VET-',YEAR(p_fecha),'-',LPAD(v_id_cita,5,'0'));

  UPDATE citas SET codigo_cita=v_codigo WHERE id_cita=v_id_cita;

  INSERT INTO detalle_cita
    (id_cita,id_servicio,cantidad,precio_unitario,duracion_minutos)
  SELECT v_id_cita,s.id_servicio,jt.cantidad,s.precio,s.duracion_minutos
  FROM JSON_TABLE(p_servicios,'$[*]' COLUMNS(
    id_servicio INT PATH '$.id_servicio',
    cantidad INT PATH '$.cantidad'
  )) AS jt
  JOIN servicios s ON s.id_servicio=jt.id_servicio;

  -- La cita pendiente representa la reserva del horario.
  COMMIT;

  SELECT v_id_cita AS id_cita,v_codigo AS codigo_cita,
         v_hora_fin AS hora_fin,v_total AS total,'Pendiente' AS estado;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `vw_servicios_mas_solicitados`
--

/*!50001 DROP VIEW IF EXISTS `vw_servicios_mas_solicitados`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_servicios_mas_solicitados` AS select `s`.`id_servicio` AS `id_servicio`,`s`.`nombre` AS `servicio`,sum(`dc`.`cantidad`) AS `cantidad_solicitada`,count(distinct `c`.`id_cita`) AS `cantidad_citas` from ((`servicios` `s` join `detalle_cita` `dc` on((`dc`.`id_servicio` = `s`.`id_servicio`))) join `citas` `c` on((`c`.`id_cita` = `dc`.`id_cita`))) where (`c`.`estado` in ('Pendiente','Confirmada','En proceso','Finalizada')) group by `s`.`id_servicio`,`s`.`nombre` order by `cantidad_solicitada` desc,`s`.`nombre` limit 5 */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 19:22:14

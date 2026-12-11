-- 智测云数据库表结构（由运行中的 MySQL 8.0 导出）
-- 用法: mysql -u root -p < database/schema.sql


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `case_folder` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '目录ID',
  `name` varchar(128) NOT NULL COMMENT '目录名称',
  `parent_id` bigint DEFAULT NULL COMMENT '父目录ID(根节点为NULL)',
  `sort` int DEFAULT '0' COMMENT '排序值',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_folder_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=522 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `case_id` bigint NOT NULL COMMENT '用例ID',
  `content` text NOT NULL COMMENT '评论内容',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_comment_case` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `plan_case` (
  `plan_id` bigint NOT NULL COMMENT '计划ID',
  `case_id` bigint NOT NULL COMMENT '用例ID',
  `executor_id` bigint DEFAULT NULL COMMENT '执行人ID',
  `execute_status` varchar(32) DEFAULT NULL COMMENT '执行状态(未测/通过/失败/阻塞)',
  PRIMARY KEY (`plan_id`,`case_id`),
  KEY `idx_plan_case_executor` (`executor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `test_case` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用例ID',
  `title` varchar(255) NOT NULL COMMENT '用例标题',
  `priority` varchar(32) DEFAULT NULL COMMENT '优先级',
  `type` varchar(32) DEFAULT NULL COMMENT '用例类型',
  `module_id` bigint DEFAULT NULL COMMENT '模块ID(历史字段)',
  `folder_id` bigint DEFAULT NULL COMMENT '目录ID',
  `owner_id` bigint DEFAULT NULL COMMENT '负责人ID',
  `precondition` text COMMENT '前置条件',
  `steps` text COMMENT '测试步骤',
  `expected_result` text COMMENT '预期结果',
  `created_by` bigint DEFAULT NULL COMMENT '创建人ID',
  `created_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_by` bigint DEFAULT NULL COMMENT '更新人ID',
  `updated_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_owner` (`owner_id`),
  KEY `idx_case_module` (`module_id`),
  KEY `idx_case_folder` (`folder_id`)
) ENGINE=InnoDB AUTO_INCREMENT=531 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `test_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `name` varchar(255) NOT NULL COMMENT '计划名称',
  `owner_id` bigint DEFAULT NULL COMMENT '负责人ID',
  `status` varchar(32) DEFAULT NULL COMMENT '状态(未开始/进行中/已完成)',
  `phase` varchar(64) DEFAULT NULL COMMENT '阶段',
  `project` varchar(128) DEFAULT NULL COMMENT '项目名称',
  `pass_rate` double DEFAULT NULL COMMENT '通过率',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  PRIMARY KEY (`id`),
  KEY `idx_plan_owner` (`owner_id`),
  KEY `idx_plan_start` (`start_time`),
  KEY `idx_plan_end` (`end_time`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(64) NOT NULL COMMENT '登录账号',
  `password` varchar(128) NOT NULL COMMENT '登录密码',
  `name` varchar(64) NOT NULL COMMENT '姓名',
  `status` varchar(16) NOT NULL COMMENT '状态(启用/禁用)',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


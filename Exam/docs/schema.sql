-- 员工考试系统 MySQL 8 建表脚本
-- 使用前请创建库并调整字符集（与 application.yml 中库名一致）

CREATE DATABASE IF NOT EXISTS exam_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE exam_db;

-- ----------------------------
-- 用户（经理 / 员工）
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(64)  NOT NULL,
  password      VARCHAR(128) NOT NULL,
  real_name     VARCHAR(64)  NULL,
  role          VARCHAR(32)  NOT NULL COMMENT 'MANAGER / EMPLOYEE',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  create_time   DATETIME     NULL,
  update_time   DATETIME     NULL,
  UNIQUE KEY uk_username (username),
  KEY idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 课程
-- ----------------------------
CREATE TABLE IF NOT EXISTS course (
  id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
  title         VARCHAR(200)  NOT NULL,
  description   TEXT          NULL,
  cover_url     VARCHAR(500)  NULL,
  publisher_id  BIGINT        NOT NULL,
  published     TINYINT       NOT NULL DEFAULT 0 COMMENT '0未发布 1已发布',
  create_time   DATETIME      NULL,
  update_time   DATETIME      NULL,
  KEY idx_publisher (publisher_id),
  KEY idx_published (published),
  CONSTRAINT fk_course_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 课程视频
-- ----------------------------
CREATE TABLE IF NOT EXISTS course_video (
  id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
  course_id     BIGINT        NOT NULL,
  title         VARCHAR(200)  NOT NULL,
  video_url     VARCHAR(1000) NOT NULL,
  duration_sec  INT           NOT NULL DEFAULT 0,
  sort_order    INT           NOT NULL DEFAULT 0,
  create_time   DATETIME      NULL,
  KEY idx_course_sort (course_id, sort_order),
  CONSTRAINT fk_video_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 考试（exam 为保留字，使用反引号）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `exam` (
  id               BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
  course_id        BIGINT        NULL COMMENT '可空，独立考试',
  title            VARCHAR(200)  NOT NULL,
  description      TEXT          NULL,
  publisher_id     BIGINT        NOT NULL,
  duration_minutes INT           NOT NULL DEFAULT 60,
  pass_score       INT           NOT NULL DEFAULT 60,
  total_score      INT           NOT NULL DEFAULT 0,
  published        TINYINT       NOT NULL DEFAULT 0,
  create_time      DATETIME      NULL,
  update_time      DATETIME      NULL,
  KEY idx_exam_publisher (publisher_id),
  KEY idx_exam_published (published),
  KEY idx_exam_course (course_id),
  CONSTRAINT fk_exam_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id),
  CONSTRAINT fk_exam_course FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 试题
-- ----------------------------
CREATE TABLE IF NOT EXISTS exam_question (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  exam_id     BIGINT       NOT NULL,
  type        VARCHAR(32)  NOT NULL COMMENT 'SINGLE / MULTIPLE / ESSAY',
  content     TEXT         NOT NULL,
  score       INT          NOT NULL,
  sort_order  INT          NOT NULL DEFAULT 0,
  create_time DATETIME     NULL,
  KEY idx_question_exam (exam_id, sort_order),
  CONSTRAINT fk_question_exam FOREIGN KEY (exam_id) REFERENCES `exam` (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 选项
-- ----------------------------
CREATE TABLE IF NOT EXISTS exam_option (
  id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
  question_id   BIGINT        NOT NULL,
  option_label  VARCHAR(8)    NOT NULL,
  content       VARCHAR(500)  NOT NULL,
  correct       TINYINT       NOT NULL DEFAULT 0 COMMENT '1正确',
  sort_order    INT           NOT NULL DEFAULT 0,
  KEY idx_option_question (question_id, sort_order),
  CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES exam_question (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 答卷记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS exam_record (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  exam_id     BIGINT       NOT NULL,
  user_id     BIGINT       NOT NULL,
  score       INT          NULL,
  passed      TINYINT      NULL COMMENT '1通过',
  status      VARCHAR(32)  NOT NULL COMMENT 'IN_PROGRESS / SUBMITTED',
  start_time  DATETIME     NULL,
  submit_time DATETIME     NULL,
  create_time DATETIME     NULL,
  KEY idx_record_user (user_id),
  KEY idx_record_exam (exam_id),
  KEY idx_record_user_exam (user_id, exam_id),
  CONSTRAINT fk_record_exam FOREIGN KEY (exam_id) REFERENCES `exam` (id) ON DELETE CASCADE,
  CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- 答题明细
-- ----------------------------
CREATE TABLE IF NOT EXISTS exam_answer (
  id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  record_id    BIGINT       NOT NULL,
  question_id  BIGINT       NOT NULL,
  user_choice  TEXT         NULL COMMENT '客观题: JSON 数组选项ID；主观题: 文本',
  graded_score INT          NULL,
  create_time  DATETIME     NULL,
  KEY idx_answer_record (record_id),
  CONSTRAINT fk_answer_record FOREIGN KEY (record_id) REFERENCES exam_record (id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES exam_question (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 若库已存在且无 ON DELETE CASCADE，可执行（约束名以实际为准）：
-- ALTER TABLE exam_answer DROP FOREIGN KEY fk_answer_question;
-- ALTER TABLE exam_answer ADD CONSTRAINT fk_answer_question
--   FOREIGN KEY (question_id) REFERENCES exam_question (id) ON DELETE CASCADE;

-- ----------------------------
-- 初始数据说明
-- ----------------------------
-- 默认经理账号由应用启动类 DataInitializer 首次运行时创建（若不存在用户名为 admin 的记录）：
--   用户名: admin
--   密码: admin123
-- 若希望纯 SQL 初始化，请先使用 BCrypt 生成密码哈希后执行 INSERT，例如：
-- INSERT INTO sys_user (username, password, real_name, role, status, create_time, update_time)
-- VALUES ('admin', '<BCrypt哈希>', '默认经理', 'MANAGER', 1, NOW(), NOW());

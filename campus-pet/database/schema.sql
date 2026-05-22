CREATE DATABASE IF NOT EXISTS campus_pet DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_pet;

CREATE TABLE app_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(40) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
  college VARCHAR(100),
  grade VARCHAR(50),
  phone VARCHAR(30),
  enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE pet (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  type VARCHAR(30) NOT NULL,
  breed VARCHAR(100),
  age INT,
  photo_url VARCHAR(500),
  description VARCHAR(1000),
  vaccine_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
  review_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  owner_id BIGINT NOT NULL,
  CONSTRAINT fk_pet_owner FOREIGN KEY (owner_id) REFERENCES app_user(id)
);

CREATE TABLE foster_request (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  pet_id BIGINT NOT NULL,
  requester_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  location VARCHAR(200),
  requirements VARCHAR(1000),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  CONSTRAINT fk_foster_pet FOREIGN KEY (pet_id) REFERENCES pet(id),
  CONSTRAINT fk_foster_requester FOREIGN KEY (requester_id) REFERENCES app_user(id),
  CONSTRAINT chk_foster_date CHECK (end_date > start_date)
);

CREATE TABLE foster_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  foster_request_id BIGINT NOT NULL,
  applicant_id BIGINT NOT NULL,
  message VARCHAR(1000),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  CONSTRAINT fk_application_request FOREIGN KEY (foster_request_id) REFERENCES foster_request(id),
  CONSTRAINT fk_application_user FOREIGN KEY (applicant_id) REFERENCES app_user(id)
);

CREATE TABLE adoption_post (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(150) NOT NULL,
  animal_type VARCHAR(30) NOT NULL,
  location VARCHAR(200),
  contact VARCHAR(100),
  photo_url VARCHAR(500),
  description VARCHAR(1200),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  publisher_id BIGINT NOT NULL,
  CONSTRAINT fk_adoption_publisher FOREIGN KEY (publisher_id) REFERENCES app_user(id)
);

CREATE TABLE knowledge_article (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(150) NOT NULL,
  category VARCHAR(50) NOT NULL,
  cover_url VARCHAR(500),
  content TEXT,
  published_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  actor VARCHAR(50),
  action VARCHAR(80),
  target_type VARCHAR(50),
  target_id BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO app_user (username, password, real_name, role, college, grade, phone) VALUES
('admin', 'admin123', '平台管理员', 'ADMIN', '管理学院', '教师', '13000000000'),
('student01', '123456', '宋思畅', 'STUDENT', '管理学院', '2023级', '13072783672'),
('helper01', '123456', '齐偲', 'STUDENT', '管理学院', '2023级', '15671676190');

INSERT INTO pet (name, type, breed, age, photo_url, description, vaccine_status, review_status, owner_id) VALUES
('糯米', '猫', '中华田园猫', 2, 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=900&q=80', '性格亲人，已完成基础免疫，寒假需要临时寄养。', 'COMPLETE', 'APPROVED', 2),
('奶盖', '狗', '比熊', 1, 'https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=900&q=80', '待管理员审核的宠物档案，用于展示后台审核流程。', 'PARTIAL', 'PENDING', 3);

INSERT INTO foster_request (pet_id, requester_id, start_date, end_date, location, requirements, status) VALUES
(1, 2, '2026-06-05', '2026-06-20', '黄家湖校区北苑', '每日喂食两次，保持猫砂清洁，可提供猫粮和猫砂。', 'APPROVED');

INSERT INTO adoption_post (title, animal_type, location, contact, photo_url, description, status, publisher_id) VALUES
('图书馆附近橘猫寻找领养', '猫', '图书馆东侧草坪', 'helper01 / 15671676190', 'https://images.unsplash.com/photo-1573865526739-10659fec78a5?auto=format&fit=crop&w=900&q=80', '亲人、健康状态良好，已由志愿者临时照看，希望寻找稳定领养人。', 'APPROVED', 3);

INSERT INTO knowledge_article (title, category, cover_url, content) VALUES
('假期寄养前需要准备什么', '寄养指南', 'https://images.unsplash.com/photo-1450778869180-41d0601e046e?auto=format&fit=crop&w=900&q=80', '提前准备宠物档案、疫苗记录、日常饮食说明、应急联系人和常用药品。寄养双方应确认时间、地点、费用和突发情况处理方式。'),
('宿舍养宠风险与责任清单', '责任养宠', 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=900&q=80', '宿舍空间有限，养宠需要考虑噪音、卫生、过敏、安全和校规约束。平台鼓励合规登记、科学照护和不弃养承诺。'),
('校园流浪动物救助流程', '公益领养', 'https://images.unsplash.com/photo-1508675801627-066ac4346a7b?auto=format&fit=crop&w=900&q=80', '发现疑似受伤或需要救助的动物时，先记录位置和状态，再联系志愿者或校内管理人员，避免盲目抓捕造成二次伤害。');

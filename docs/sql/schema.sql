-- ローカルMySQL（studentmanagement）のテーブル定義の控え
-- 2026-11-22 時点。実物は SHOW CREATE TABLE students; / SHOW CREATE TABLE students_courses; で確認できる。
-- 注意：テスト用H2（src/test/resources/repository-schema.sql）は id が BIGINT。MySQLは INT。

CREATE TABLE IF NOT EXISTS students (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  kana_name VARCHAR(50),
  nickname VARCHAR(50),
  email VARCHAR(255) NOT NULL,
  area VARCHAR(50) NOT NULL,
  age INT NOT NULL,
  sex VARCHAR(20) NOT NULL,
  remark VARCHAR(255),
  isDeleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS students_courses (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_name VARCHAR(100) NOT NULL,
  course_start_at DATE,
  course_end_at DATE,
  CONSTRAINT fk_students_courses_student
    FOREIGN KEY (student_id) REFERENCES students(id)
);

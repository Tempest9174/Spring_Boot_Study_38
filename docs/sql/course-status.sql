CREATE TABLE course_status (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_course_id INT NOT NULL UNIQUE,
  status VARCHAR(10) NOT NULL,
  CONSTRAINT fk_course_status_student_course
    FOREIGN KEY (student_course_id) REFERENCES students_courses(id)
);

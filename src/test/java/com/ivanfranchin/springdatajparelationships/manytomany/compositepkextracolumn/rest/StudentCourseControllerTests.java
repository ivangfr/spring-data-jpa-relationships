package com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.model.Course;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.model.CourseStudent;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.model.CourseStudentPk;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.model.Student;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.repository.CourseRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.repository.CourseStudentRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.repository.StudentRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.CourseResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.CourseStudentResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.CreateCourseRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.CreateStudentRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.StudentResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.UpdateCourseRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.UpdateCourseStudentRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.compositepkextracolumn.rest.dto.UpdateStudentRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties =
        "spring.jpa.properties.hibernate.enable_lazy_load_no_trans=true") // NOTE: Hibernate
// workaround for tests;
// not for production
@ImportTestcontainers(MyContainers.class)
class StudentCourseControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private StudentRepository studentRepository;

  @Autowired private CourseRepository courseRepository;

  @Autowired private CourseStudentRepository courseStudentRepository;

  @BeforeEach
  void setUp() {
    studentRepository.deleteAll();
    courseRepository.deleteAll();
    courseStudentRepository.deleteAll();
  }

  @Test
  void testGetStudent() {
    Student student = studentRepository.save(getDefaultStudent());

    String url = String.format(API_STUDENTS_STUDENT_ID_URL, student.getId());
    StudentResponse studentResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(StudentResponse.class)
            .getResponseBody();

    assertThat(studentResponse).isNotNull();
    assertThat(studentResponse.id()).isEqualTo(student.getId());
    assertThat(studentResponse.name()).isEqualTo(student.getName());
    assertThat(studentResponse.courses().size()).isEqualTo(0);
  }

  @Test
  void testCreateStudent() {
    CreateStudentRequest createStudentRequest = new CreateStudentRequest("Ivan Franchin");
    StudentResponse studentResponse =
        restTestClient
            .post()
            .uri(API_STUDENTS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createStudentRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(StudentResponse.class)
            .getResponseBody();

    assertThat(studentResponse).isNotNull();
    assertThat(studentResponse.id()).isNotNull();
    assertThat(studentResponse.name()).isEqualTo(createStudentRequest.name());
    assertThat(studentResponse.courses().size()).isEqualTo(0);

    Optional<Student> studentOptional = studentRepository.findById(studentResponse.id());
    assertThat(studentOptional.isPresent()).isTrue();
    studentOptional.ifPresent(s -> assertThat(s.getName()).isEqualTo(createStudentRequest.name()));
  }

  @Test
  void testUpdateStudent() {
    Student student = studentRepository.save(getDefaultStudent());
    UpdateStudentRequest updateStudentRequest = new UpdateStudentRequest("Steve Jobs");

    String url = String.format(API_STUDENTS_STUDENT_ID_URL, student.getId());
    StudentResponse studentResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateStudentRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(StudentResponse.class)
            .getResponseBody();

    assertThat(studentResponse).isNotNull();
    assertThat(studentResponse.name()).isEqualTo(updateStudentRequest.name());

    Optional<Student> studentOptional = studentRepository.findById(student.getId());
    assertThat(studentOptional.isPresent()).isTrue();
    studentOptional.ifPresent(s -> assertThat(s.getName()).isEqualTo(updateStudentRequest.name()));
  }

  @Test
  void testDeleteStudent() {
    Student student = studentRepository.save(getDefaultStudent());

    String url = String.format(API_STUDENTS_STUDENT_ID_URL, student.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Student> studentOptional = studentRepository.findById(student.getId());
    assertThat(studentOptional.isPresent()).isFalse();
  }

  @Test
  void testGetCourse() {
    Course course = courseRepository.save(getDefaultCourse());

    String url = String.format(API_COURSES_COURSE_ID_URL, course.getId());
    CourseResponse courseResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(CourseResponse.class)
            .getResponseBody();

    assertThat(courseResponse).isNotNull();
    assertThat(courseResponse.id()).isEqualTo(course.getId());
    assertThat(courseResponse.name()).isEqualTo(course.getName());
    assertThat(courseResponse.students().size()).isEqualTo(0);
  }

  @Test
  void testCreateCourse() {
    CreateCourseRequest createCourseRequest = new CreateCourseRequest("Java 8");
    CourseResponse courseResponse =
        restTestClient
            .post()
            .uri(API_COURSES_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createCourseRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(CourseResponse.class)
            .getResponseBody();

    assertThat(courseResponse).isNotNull();
    assertThat(courseResponse.id()).isNotNull();
    assertThat(courseResponse.name()).isEqualTo(createCourseRequest.name());
    assertThat(courseResponse.students().size()).isEqualTo(0);

    Optional<Course> courseOptional = courseRepository.findById(courseResponse.id());
    assertThat(courseOptional.isPresent()).isTrue();
    courseOptional.ifPresent(c -> assertThat(c.getName()).isEqualTo(createCourseRequest.name()));
  }

  @Test
  void testUpdateCourse() {
    Course course = courseRepository.save(getDefaultCourse());
    UpdateCourseRequest updateCourseRequest = new UpdateCourseRequest("Springboot");

    String url = String.format(API_COURSES_COURSE_ID_URL, course.getId());
    CourseResponse courseResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateCourseRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(CourseResponse.class)
            .getResponseBody();

    assertThat(courseResponse).isNotNull();
    assertThat(courseResponse.name()).isEqualTo(updateCourseRequest.name());

    Optional<Course> courseOptional = courseRepository.findById(course.getId());
    assertThat(courseOptional.isPresent()).isTrue();
    courseOptional.ifPresent(c -> assertThat(c.getName()).isEqualTo(updateCourseRequest.name()));
  }

  @Test
  void testDeleteCourse() {
    Course course = courseRepository.save(getDefaultCourse());

    String url = String.format(API_COURSES_COURSE_ID_URL, course.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Course> courseOptional = courseRepository.findById(course.getId());
    assertThat(courseOptional.isPresent()).isFalse();
  }

  @Test
  void testEnrollStudentInCourse() {
    Course course = courseRepository.save(getDefaultCourse());
    Student student = studentRepository.save(getDefaultStudent());

    String url =
        String.format(
            API_COURSES_COURSE_ID_STUDENTS_STUDENT_ID_URL, course.getId(), student.getId());
    CourseStudentResponse courseStudentResponse =
        restTestClient
            .post()
            .uri(url)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(CourseStudentResponse.class)
            .getResponseBody();

    assertThat(courseStudentResponse).isNotNull();
    assertThat(courseStudentResponse.course().id()).isEqualTo(course.getId());
    assertThat(courseStudentResponse.course().name()).isEqualTo(course.getName());
    assertThat(courseStudentResponse.student().id()).isEqualTo(student.getId());
    assertThat(courseStudentResponse.student().name()).isEqualTo(student.getName());
    assertThat(courseStudentResponse.registrationDate()).isNotNull();
    assertThat(courseStudentResponse.grade()).isNull();

    Optional<Course> courseOptional = courseRepository.findById(course.getId());
    assertThat(courseOptional.isPresent()).isTrue();
    courseOptional.ifPresent(c -> assertThat(c.getStudents().size()).isEqualTo(1));

    Optional<Student> studentOptional = studentRepository.findById(student.getId());
    assertThat(studentOptional.isPresent()).isTrue();
    studentOptional.ifPresent(s -> assertThat(s.getCourses().size()).isEqualTo(1));

    CourseStudentPk courseStudentPk = new CourseStudentPk(course.getId(), student.getId());
    Optional<CourseStudent> courseStudentOptional =
        courseStudentRepository.findById(courseStudentPk);
    assertThat(courseStudentOptional.isPresent()).isTrue();
    courseStudentOptional.ifPresent(cs -> {
      assertThat(cs.getStudent()).isEqualTo(student);
      assertThat(cs.getCourse()).isEqualTo(course);
      assertThat(cs.getRegistrationDate()).isNotNull();
    });
  }

  @Test
  void testUnregisterStudentOfCourse() {
    Course course = courseRepository.save(getDefaultCourse());
    Student student = studentRepository.save(getDefaultStudent());

    CourseStudent courseStudent = new CourseStudent();
    courseStudent.setCourse(course);
    courseStudent.setStudent(student);
    courseStudentRepository.save(courseStudent);

    String url =
        String.format(
            API_COURSES_COURSE_ID_STUDENTS_STUDENT_ID_URL, course.getId(), student.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Course> courseOptional = courseRepository.findById(course.getId());
    assertThat(courseOptional.isPresent()).isTrue();
    courseOptional.ifPresent(c -> assertThat(c.getStudents().size()).isEqualTo(0));

    Optional<Student> studentOptional = studentRepository.findById(student.getId());
    assertThat(studentOptional.isPresent()).isTrue();
    studentOptional.ifPresent(s -> assertThat(s.getCourses().size()).isEqualTo(0));

    CourseStudentPk courseStudentPk = new CourseStudentPk(course.getId(), student.getId());
    Optional<CourseStudent> courseStudentOptional =
        courseStudentRepository.findById(courseStudentPk);
    assertThat(courseStudentOptional.isPresent()).isFalse();
  }

  @Test
  void testUpdateStudentDataInCourse() {
    Course course = courseRepository.save(getDefaultCourse());
    Student student = studentRepository.save(getDefaultStudent());

    CourseStudent courseStudent = new CourseStudent();
    courseStudent.setCourse(course);
    courseStudent.setStudent(student);
    courseStudentRepository.save(courseStudent);

    UpdateCourseStudentRequest updateCourseStudentRequest =
        new UpdateCourseStudentRequest((short) 8);

    String url =
        String.format(
            API_COURSES_COURSE_ID_STUDENTS_STUDENT_ID_URL, course.getId(), student.getId());
    CourseStudentResponse courseStudentResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateCourseStudentRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(CourseStudentResponse.class)
            .getResponseBody();

    assertThat(courseStudentResponse).isNotNull();
    assertThat(courseStudentResponse.course().id()).isEqualTo(course.getId());
    assertThat(courseStudentResponse.course().name()).isEqualTo(course.getName());
    assertThat(courseStudentResponse.student().id()).isEqualTo(student.getId());
    assertThat(courseStudentResponse.student().name()).isEqualTo(student.getName());
    assertThat(courseStudentResponse.registrationDate()).isNotNull();
    assertThat(courseStudentResponse.grade()).isEqualTo(updateCourseStudentRequest.grade());

    CourseStudentPk courseStudentPk = new CourseStudentPk(course.getId(), student.getId());
    Optional<CourseStudent> courseStudentOptional =
        courseStudentRepository.findById(courseStudentPk);
    assertThat(courseStudentOptional.isPresent()).isTrue();
    courseStudentOptional.ifPresent(cs -> {
      assertThat(cs.getStudent()).isEqualTo(student);
      assertThat(cs.getCourse()).isEqualTo(course);
      assertThat(cs.getRegistrationDate()).isNotNull();
      assertThat(cs.getGrade()).isEqualTo(updateCourseStudentRequest.grade());
    });
  }

  private Student getDefaultStudent() {
    Student student = new Student();
    student.setName("Ivan Franchin");
    return student;
  }

  private Course getDefaultCourse() {
    Course course = new Course();
    course.setName("Java 8");
    return course;
  }

  private static final String API_STUDENTS_URL = "/api/students";
  private static final String API_STUDENTS_STUDENT_ID_URL = "/api/students/%s";
  private static final String API_COURSES_URL = "/api/courses";
  private static final String API_COURSES_COURSE_ID_URL = "/api/courses/%s";
  private static final String API_COURSES_COURSE_ID_STUDENTS_STUDENT_ID_URL =
      "/api/courses/%s/students/%s";
}

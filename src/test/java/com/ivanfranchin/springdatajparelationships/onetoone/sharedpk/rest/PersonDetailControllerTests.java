package com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.model.Person;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.model.PersonDetail;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.repository.PersonRepository;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest.dto.CreatePersonDetailRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest.dto.CreatePersonRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest.dto.PersonResponse;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest.dto.UpdatePersonDetailRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.sharedpk.rest.dto.UpdatePersonRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ImportTestcontainers(MyContainers.class)
class PersonDetailControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private PersonRepository personRepository;

  @BeforeEach
  void setUp() {
    personRepository.deleteAll();
  }

  @Test
  void testGetPerson() {
    Person person = personRepository.save(getDefaultPerson());

    String url = String.format(API_PERSONS_PERSON_ID_URL, person.getId());
    PersonResponse personResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(PersonResponse.class)
            .getResponseBody();

    assertThat(personResponse.id()).isEqualTo(person.getId());
    assertThat(personResponse.name()).isEqualTo(person.getName());
    assertThat(personResponse.personDetail()).isNull();
  }

  @Test
  void testCreatePerson() {
    CreatePersonRequest createPersonRequest = new CreatePersonRequest("Ivan Franchin");
    PersonResponse personResponse =
        restTestClient
            .post()
            .uri(API_PERSONS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createPersonRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(PersonResponse.class)
            .getResponseBody();

    assertThat(personResponse.id()).isNotNull();
    assertThat(personResponse.name()).isEqualTo(createPersonRequest.name());
    assertThat(personResponse.personDetail()).isNull();

    Optional<Person> personOptional = personRepository.findById(personResponse.id());
    assertThat(personOptional.isPresent()).isTrue();
    personOptional.ifPresent(p -> assertThat(p.getName()).isEqualTo(createPersonRequest.name()));
  }

  @Test
  void testUpdatePerson() {
    Person person = personRepository.save(getDefaultPerson());
    UpdatePersonRequest updatePersonRequest = new UpdatePersonRequest("Ivan Franchin 2");

    String url = String.format(API_PERSONS_PERSON_ID_URL, person.getId());
    PersonResponse personResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updatePersonRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(PersonResponse.class)
            .getResponseBody();

    assertThat(personResponse.name()).isEqualTo(updatePersonRequest.name());

    Optional<Person> personOptional = personRepository.findById(person.getId());
    assertThat(personOptional.isPresent()).isTrue();
    personOptional.ifPresent(p -> assertThat(p.getName()).isEqualTo(updatePersonRequest.name()));
  }

  @Test
  void testDeletePerson() {
    Person person = personRepository.save(getDefaultPerson());

    String url = String.format(API_PERSONS_PERSON_ID_URL, person.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Person> personOptional = personRepository.findById(person.getId());
    assertThat(personOptional.isPresent()).isFalse();
  }

  @Test
  void testAddPersonDetail() {
    Person person = personRepository.save(getDefaultPerson());
    CreatePersonDetailRequest createPersonDetailRequest =
        new CreatePersonDetailRequest("More information about the person");

    String url = String.format(API_PERSONS_PERSON_ID_PERSON_DETAILS_URL, person.getId());
    PersonResponse personResponse =
        restTestClient
            .post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createPersonDetailRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(PersonResponse.class)
            .getResponseBody();

    assertThat(personResponse.personDetail()).isNotNull();
    assertThat(personResponse.personDetail().id()).isEqualTo(person.getId());
    assertThat(personResponse.personDetail().description())
        .isEqualTo(createPersonDetailRequest.description());

    Optional<Person> personOptional = personRepository.findById(personResponse.id());
    assertThat(personOptional.isPresent()).isTrue();
    personOptional.ifPresent(p -> {
      assertThat(p.getPersonDetail().getId()).isEqualTo(person.getId());
      assertThat(p.getPersonDetail().getDescription())
          .isEqualTo(createPersonDetailRequest.description());
    });
  }

  @Test
  void testUpdatePersonDetail() {
    Person person = getDefaultPerson();
    person.addPersonDetail(getDefaultPersonDetail());
    person = personRepository.save(person);

    UpdatePersonDetailRequest updatePersonDetailRequest =
        new UpdatePersonDetailRequest("New information about the person");

    String url = String.format(API_PERSONS_PERSON_ID_PERSON_DETAILS_URL, person.getId());
    PersonResponse personResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updatePersonDetailRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(PersonResponse.class)
            .getResponseBody();

    assertThat(personResponse.personDetail()).isNotNull();
    assertThat(personResponse.personDetail().description())
        .isEqualTo(updatePersonDetailRequest.description());

    Optional<Person> personOptional = personRepository.findById(person.getId());
    assertThat(personOptional.isPresent()).isTrue();
    personOptional.ifPresent(p -> {
      assertThat(p.getPersonDetail()).isNotNull();
      assertThat(p.getPersonDetail().getDescription())
          .isEqualTo(updatePersonDetailRequest.description());
    });
  }

  @Disabled
  // Hibernate doesn't allow to delete the person-details
  @Test
  void testDeletePersonDetail() {
    Person person = getDefaultPerson();
    PersonDetail personDetail = getDefaultPersonDetail();
    person.addPersonDetail(personDetail);
    person = personRepository.save(person);

    String url = String.format(API_PERSONS_PERSON_ID_PERSON_DETAILS_URL, person.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Person> personOptional = personRepository.findById(person.getId());
    assertThat(personOptional.isPresent()).isTrue();
    personOptional.ifPresent(p -> assertThat(p.getPersonDetail()).isNull());
  }

  private Person getDefaultPerson() {
    Person person = new Person();
    person.setName("Ivan Franchin");
    return person;
  }

  private PersonDetail getDefaultPersonDetail() {
    PersonDetail personDetail = new PersonDetail();
    personDetail.setDescription("More information about the person");
    return personDetail;
  }

  private static final String API_PERSONS_URL = "/api/persons";
  private static final String API_PERSONS_PERSON_ID_URL = "/api/persons/%s";
  private static final String API_PERSONS_PERSON_ID_PERSON_DETAILS_URL =
      "/api/persons/%s/person-details";
}

package com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.model.Book;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.model.Writer;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.repository.BookRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.repository.WriterRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.BookResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.CreateBookRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.CreateWriterRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.UpdateBookRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.UpdateWriterRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.rest.dto.WriterResponse;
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
class WriterBookControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private WriterRepository writerRepository;

  @Autowired private BookRepository bookRepository;

  @BeforeEach
  void setUp() {
    bookRepository.deleteAll();
    writerRepository.deleteAll();
  }

  @Test
  void testGetWriter() {
    Writer writer = writerRepository.save(getDefaultWriter());

    String url = String.format(API_WRITERS_WRITER_ID_URL, writer.getId());
    WriterResponse writerResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(WriterResponse.class)
            .getResponseBody();

    assertThat(writerResponse.id()).isEqualTo(writer.getId());
    assertThat(writerResponse.name()).isEqualTo(writer.getName());
    assertThat(writerResponse.books().size()).isEqualTo(0);
  }

  @Test
  void testCreateWriter() {
    CreateWriterRequest createWriterRequest = new CreateWriterRequest("Ivan Franchin");
    WriterResponse writerResponse =
        restTestClient
            .post()
            .uri(API_WRITERS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createWriterRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(WriterResponse.class)
            .getResponseBody();

    assertThat(writerResponse.id()).isNotNull();
    assertThat(writerResponse.name()).isEqualTo(createWriterRequest.name());
    assertThat(writerResponse.books().size()).isEqualTo(0);

    Optional<Writer> writerOptional = writerRepository.findById(writerResponse.id());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> assertThat(w.getName()).isEqualTo(createWriterRequest.name()));
  }

  @Test
  void testUpdateWriter() {
    Writer writer = writerRepository.save(getDefaultWriter());
    UpdateWriterRequest updateWriterRequest = new UpdateWriterRequest("Steve Jobs");

    String url = String.format(API_WRITERS_WRITER_ID_URL, writer.getId());
    WriterResponse writerResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateWriterRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(WriterResponse.class)
            .getResponseBody();

    assertThat(writerResponse.name()).isEqualTo(updateWriterRequest.name());

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> assertThat(w.getName()).isEqualTo(updateWriterRequest.name()));
  }

  @Test
  void testDeleteWriter() {
    Writer writer = writerRepository.save(getDefaultWriter());

    String url = String.format(API_WRITERS_WRITER_ID_URL, writer.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isFalse();
  }

  @Test
  void testAddWriterBook() {
    final Writer writer = writerRepository.save(getDefaultWriter());
    final Book book = bookRepository.save(getDefaultBook());

    String url =
        String.format(API_WRITERS_WRITER_ID_BOOKS_BOOK_ID_URL, writer.getId(), book.getId());
    WriterResponse writerResponse =
        restTestClient
            .post()
            .uri(url)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(WriterResponse.class)
            .getResponseBody();

    assertThat(writerResponse.id()).isEqualTo(writer.getId());
    assertThat(writerResponse.name()).isEqualTo(writer.getName());
    assertThat(writerResponse.books().size()).isEqualTo(1);
    assertThat(writerResponse.books().getFirst().id()).isEqualTo(book.getId());

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> {
      assertThat(w.getBooks().size()).isEqualTo(1);
      assertThat(w.getBooks().contains(book)).isTrue();
    });

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> {
      assertThat(b.getWriters().size()).isEqualTo(1);
      assertThat(b.getWriters().contains(writer)).isTrue();
    });
  }

  @Test
  void testRemoveWriterBook() {
    Book book = bookRepository.save(getDefaultBook());

    Writer writer = getDefaultWriter();
    writer.addBook(book);
    writer = writerRepository.save(writer);

    String url =
        String.format(API_WRITERS_WRITER_ID_BOOKS_BOOK_ID_URL, writer.getId(), book.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> assertThat(w.getBooks().size()).isEqualTo(0));

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> assertThat(b.getWriters().size()).isEqualTo(0));
  }

  @Test
  void testGetBook() {
    Book book = bookRepository.save(getDefaultBook());

    String url = String.format(API_BOOKS_BOOK_ID_URL, book.getId());
    BookResponse bookResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(BookResponse.class)
            .getResponseBody();

    assertThat(bookResponse.id()).isEqualTo(book.getId());
    assertThat(bookResponse.name()).isEqualTo(book.getName());
    assertThat(bookResponse.writers().size()).isEqualTo(0);
  }

  @Test
  void testCreateBook() {
    CreateBookRequest createBookRequest = new CreateBookRequest("Introduction to Java 8");
    BookResponse bookResponse =
        restTestClient
            .post()
            .uri(API_BOOKS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createBookRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(BookResponse.class)
            .getResponseBody();

    assertThat(bookResponse.id()).isNotNull();
    assertThat(bookResponse.name()).isEqualTo(createBookRequest.name());
    assertThat(bookResponse.writers().size()).isEqualTo(0);

    Optional<Book> bookOptional = bookRepository.findById(bookResponse.id());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> assertThat(b.getName()).isEqualTo(createBookRequest.name()));
  }

  @Test
  void testUpdateBook() {
    Book book = bookRepository.save(getDefaultBook());
    UpdateBookRequest updateBookRequest = new UpdateBookRequest("Introduction to Java 11");

    String url = String.format(API_BOOKS_BOOK_ID_URL, book.getId());
    BookResponse bookResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateBookRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(BookResponse.class)
            .getResponseBody();

    assertThat(bookResponse.name()).isEqualTo(updateBookRequest.name());

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> assertThat(b.getName()).isEqualTo(updateBookRequest.name()));
  }

  @Test
  void testDeleteBook() {
    Book book = bookRepository.save(getDefaultBook());

    String url = String.format(API_BOOKS_BOOK_ID_URL, book.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isFalse();
  }

  @Test
  void testAddBookWriter() {
    Book book = bookRepository.save(getDefaultBook());
    Writer writer = writerRepository.save(getDefaultWriter());

    String url =
        String.format(API_BOOKS_BOOK_ID_WRITERS_WRITER_ID_URL, book.getId(), writer.getId());
    BookResponse bookResponse =
        restTestClient
            .post()
            .uri(url)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(BookResponse.class)
            .getResponseBody();

    assertThat(bookResponse.id()).isEqualTo(book.getId());
    assertThat(bookResponse.name()).isEqualTo(book.getName());
    assertThat(bookResponse.writers().size()).isEqualTo(1);
    assertThat(bookResponse.writers().getFirst().id()).isEqualTo(writer.getId());

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> {
      assertThat(b.getWriters().size()).isEqualTo(1);
      assertThat(b.getWriters().contains(writer)).isTrue();
    });

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> {
      assertThat(w.getBooks().size()).isEqualTo(1);
      assertThat(w.getBooks().contains(book)).isTrue();
    });
  }

  @Test
  void testRemoveBookWriter() {
    Book book = bookRepository.save(getDefaultBook());
    Writer writer = writerRepository.save(getDefaultWriter());

    String url =
        String.format(API_BOOKS_BOOK_ID_WRITERS_WRITER_ID_URL, book.getId(), writer.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Book> bookOptional = bookRepository.findById(book.getId());
    assertThat(bookOptional.isPresent()).isTrue();
    bookOptional.ifPresent(b -> assertThat(b.getWriters().size()).isEqualTo(0));

    Optional<Writer> writerOptional = writerRepository.findById(writer.getId());
    assertThat(writerOptional.isPresent()).isTrue();
    writerOptional.ifPresent(w -> assertThat(w.getBooks().size()).isEqualTo(0));
  }

  private Writer getDefaultWriter() {
    Writer writer = new Writer();
    writer.setName("Ivan Franchin");
    return writer;
  }

  private Book getDefaultBook() {
    Book book = new Book();
    book.setName("Introduction to Java 8");
    return book;
  }

  private static final String API_WRITERS_URL = "/api/writers";
  private static final String API_WRITERS_WRITER_ID_URL = "/api/writers/%s";
  private static final String API_BOOKS_URL = "/api/books";
  private static final String API_BOOKS_BOOK_ID_URL = "/api/books/%s";
  private static final String API_WRITERS_WRITER_ID_BOOKS_BOOK_ID_URL = "/api/writers/%s/books/%s";
  private static final String API_BOOKS_BOOK_ID_WRITERS_WRITER_ID_URL = "/api/books/%s/writers/%s";
}

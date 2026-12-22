package com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.model.Article;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.model.Comment;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.model.Reviewer;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.repository.ArticleRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.repository.CommentRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.repository.ReviewerRepository;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.ArticleResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.CommentResponse;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.CreateArticleRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.CreateCommentRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.CreateReviewerRequest;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.rest.dto.ReviewerResponse;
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
class ReviewerArticleControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private ReviewerRepository reviewerRepository;

  @Autowired private ArticleRepository articleRepository;

  @Autowired private CommentRepository commentRepository;

  @BeforeEach
  void setUp() {
    reviewerRepository.deleteAll();
    articleRepository.deleteAll();
    commentRepository.deleteAll();
  }

  @Test
  void testGetReviewer() {
    Reviewer reviewer = reviewerRepository.save(getDefaultReviewer());

    String url = String.format(API_REVIEWERS_REVIEWER_ID_URL, reviewer.getId());
    ReviewerResponse reviewerResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(ReviewerResponse.class)
            .getResponseBody();

    assertThat(reviewerResponse).isNotNull();
    assertThat(reviewerResponse.id()).isEqualTo(reviewer.getId());
    assertThat(reviewerResponse.name()).isEqualTo(reviewer.getName());
    assertThat(reviewerResponse.comments().size()).isEqualTo(0);
  }

  @Test
  void testCreateReviewer() {
    CreateReviewerRequest createReviewerRequest = new CreateReviewerRequest("Ivan Franchin");
    ReviewerResponse reviewerResponse =
        restTestClient
            .post()
            .uri(API_REVIEWERS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createReviewerRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(ReviewerResponse.class)
            .getResponseBody();

    assertThat(reviewerResponse).isNotNull();
    assertThat(reviewerResponse.id()).isNotNull();
    assertThat(reviewerResponse.name()).isEqualTo(createReviewerRequest.name());
    assertThat(reviewerResponse.comments().size()).isEqualTo(0);

    Optional<Reviewer> reviewerOptional = reviewerRepository.findById(reviewerResponse.id());
    assertThat(reviewerOptional.isPresent()).isTrue();
    reviewerOptional.ifPresent(
        r -> assertThat(r.getName()).isEqualTo(createReviewerRequest.name()));
  }

  @Test
  void testDeleteReviewer() {
    Reviewer reviewer = reviewerRepository.save(getDefaultReviewer());

    String url = String.format(API_REVIEWERS_REVIEWER_ID_URL, reviewer.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Reviewer> reviewerOptional = reviewerRepository.findById(reviewer.getId());
    assertThat(reviewerOptional.isPresent()).isFalse();
  }

  @Test
  void testGetArticle() {
    Article article = articleRepository.save(getDefaultArticle());

    String url = String.format(API_ARTICLES_ARTICLE_ID_URL, article.getId());
    ArticleResponse articleResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(ArticleResponse.class)
            .getResponseBody();

    assertThat(articleResponse).isNotNull();
    assertThat(articleResponse.id()).isEqualTo(article.getId());
    assertThat(articleResponse.title()).isEqualTo(article.getTitle());
    assertThat(articleResponse.comments().size()).isEqualTo(0);
  }

  @Test
  void testCreateArticle() {
    CreateArticleRequest createArticleRequest = new CreateArticleRequest("MySQL, new features");
    ArticleResponse articleResponse =
        restTestClient
            .post()
            .uri(API_ARTICLES_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createArticleRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(ArticleResponse.class)
            .getResponseBody();

    assertThat(articleResponse).isNotNull();
    assertThat(articleResponse.id()).isNotNull();
    assertThat(articleResponse.title()).isEqualTo(createArticleRequest.title());
    assertThat(articleResponse.comments().size()).isEqualTo(0);

    Optional<Article> articleOptional = articleRepository.findById(articleResponse.id());
    assertThat(articleOptional.isPresent()).isTrue();
    articleOptional.ifPresent(
        a -> assertThat(a.getTitle()).isEqualTo(createArticleRequest.title()));
  }

  @Test
  void testDeleteArticle() {
    Article article = articleRepository.save(getDefaultArticle());

    String url = String.format(API_ARTICLES_ARTICLE_ID_URL, article.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Article> articleOptional = articleRepository.findById(article.getId());
    assertThat(articleOptional.isPresent()).isFalse();
  }

  @Test
  void testGetComment() {
    Reviewer reviewer = reviewerRepository.save(getDefaultReviewer());
    Article article = articleRepository.save(getDefaultArticle());

    Comment comment = getDefaultComment();
    comment.setReviewer(reviewer);
    comment.setArticle(article);
    comment = commentRepository.save(comment);

    String url = String.format(API_COMMENTS_COMMENT_ID_URL, comment.getId());
    CommentResponse commentResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(CommentResponse.class)
            .getResponseBody();

    assertThat(commentResponse).isNotNull();
    assertThat(commentResponse.id()).isEqualTo(comment.getId());
    assertThat(commentResponse.text()).isEqualTo(comment.getText());
    assertThat(commentResponse.reviewer().id()).isEqualTo(reviewer.getId());
    assertThat(commentResponse.reviewer().name()).isEqualTo(reviewer.getName());
    assertThat(commentResponse.article().id()).isEqualTo(article.getId());
    assertThat(commentResponse.article().title()).isEqualTo(article.getTitle());
  }

  @Test
  void testCreateComment() {
    Reviewer reviewer = reviewerRepository.save(getDefaultReviewer());
    Article article = articleRepository.save(getDefaultArticle());

    CreateCommentRequest createCommentRequest =
        new CreateCommentRequest(reviewer.getId(), article.getId(), "This is a very good article");
    CommentResponse commentResponse =
        restTestClient
            .post()
            .uri(API_COMMENTS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createCommentRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(CommentResponse.class)
            .getResponseBody();

    assertThat(commentResponse).isNotNull();
    assertThat(commentResponse.id()).isNotNull();
    assertThat(commentResponse.text()).isEqualTo(createCommentRequest.text());
    assertThat(commentResponse.reviewer().id()).isEqualTo(reviewer.getId());
    assertThat(commentResponse.article().id()).isEqualTo(article.getId());

    Optional<Comment> commentOptional = commentRepository.findById(commentResponse.id());
    assertThat(commentOptional.isPresent()).isTrue();
    commentOptional.ifPresent(c -> {
      assertThat(c.getText()).isEqualTo(createCommentRequest.text());
      assertThat(c.getReviewer().getId()).isEqualTo(reviewer.getId());
      assertThat(c.getArticle().getId()).isEqualTo(article.getId());
    });

    Optional<Reviewer> reviewerOptional = reviewerRepository.findById(reviewer.getId());
    assertThat(reviewerOptional.isPresent()).isTrue();
    reviewerOptional.ifPresent(r -> {
      assertThat(r.getComments().size()).isEqualTo(1);
      commentOptional.ifPresent(c -> assertThat(r.getComments().contains(c)).isTrue());
    });

    Optional<Article> articleOptional = articleRepository.findById(article.getId());
    assertThat(articleOptional.isPresent()).isTrue();
    articleOptional.ifPresent(a -> {
      assertThat(a.getComments().size()).isEqualTo(1);
      commentOptional.ifPresent(c -> assertThat(a.getComments().contains(c)).isTrue());
    });
  }

  @Test
  void testDeleteComment() {
    Reviewer reviewer = reviewerRepository.save(getDefaultReviewer());
    Article article = articleRepository.save(getDefaultArticle());

    Comment comment = getDefaultComment();
    comment.setReviewer(reviewer);
    comment.setArticle(article);
    comment = commentRepository.save(comment);

    String url = String.format(API_COMMENTS_COMMENT_ID_URL, comment.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Comment> commentOptional = commentRepository.findById(comment.getId());
    assertThat(commentOptional.isPresent()).isFalse();

    Optional<Reviewer> reviewerOptional = reviewerRepository.findById(reviewer.getId());
    assertThat(reviewerOptional.isPresent()).isTrue();
    reviewerOptional.ifPresent(r -> assertThat(r.getComments().size()).isEqualTo(0));

    Optional<Article> articleOptional = articleRepository.findById(article.getId());
    assertThat(articleOptional.isPresent()).isTrue();
    articleOptional.ifPresent(a -> assertThat(a.getComments().size()).isEqualTo(0));
  }

  private Reviewer getDefaultReviewer() {
    Reviewer reviewer = new Reviewer();
    reviewer.setName("Ivan Franchin");
    return reviewer;
  }

  private Article getDefaultArticle() {
    Article article = new Article();
    article.setTitle("Article about Springboot test");
    return article;
  }

  private Comment getDefaultComment() {
    Comment comment = new Comment();
    comment.setText("Good article");
    return comment;
  }

  private static final String API_REVIEWERS_URL = "/api/reviewers";
  private static final String API_REVIEWERS_REVIEWER_ID_URL = "/api/reviewers/%s";
  private static final String API_ARTICLES_URL = "/api/articles";
  private static final String API_ARTICLES_ARTICLE_ID_URL = "/api/articles/%s";
  private static final String API_COMMENTS_URL = "/api/comments";
  private static final String API_COMMENTS_COMMENT_ID_URL = "/api/comments/%s";
}

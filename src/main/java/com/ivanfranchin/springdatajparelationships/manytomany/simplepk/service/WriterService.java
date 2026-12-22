package com.ivanfranchin.springdatajparelationships.manytomany.simplepk.service;

import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.exception.WriterNotFoundException;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.model.Writer;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepk.repository.WriterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class WriterService {

  private final WriterRepository writerRepository;

  public Writer validateAndGetWriter(Long id) {
    return writerRepository.findById(id).orElseThrow(() -> new WriterNotFoundException(id));
  }

  public Writer saveWriter(Writer writer) {
    return writerRepository.save(writer);
  }

  public void deleteWriter(Writer writer) {
    writerRepository.delete(writer);
  }
}

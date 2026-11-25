package com.onetuks.xsd_util_back.snippet;

import com.onetuks.xsd_util_back.snippet.SnippetDtos.Detail;
import com.onetuks.xsd_util_back.snippet.SnippetDtos.SaveRequest;
import com.onetuks.xsd_util_back.snippet.SnippetDtos.Summary;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/snippets")
public class SnippetController {

  private final SnippetService service;

  public SnippetController(SnippetService service) {
    this.service = service;
  }

  @GetMapping
  public List<Summary> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  public Detail get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  public ResponseEntity<Detail> create(@Valid @RequestBody SaveRequest req) {
    Detail created = service.create(req);
    return ResponseEntity.created(URI.create("/api/snippets/" + created.id())).body(created);
  }

  @PutMapping("/{id}")
  public Detail update(@PathVariable Long id, @Valid @RequestBody SaveRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}

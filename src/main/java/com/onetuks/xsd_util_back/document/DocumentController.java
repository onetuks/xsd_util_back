package com.onetuks.xsd_util_back.document;

import com.onetuks.xsd_util_back.document.DocumentDtos.Detail;
import com.onetuks.xsd_util_back.document.DocumentDtos.SaveRequest;
import com.onetuks.xsd_util_back.document.DocumentDtos.Summary;
import com.onetuks.xsd_util_back.document.DocumentDtos.VersionDetail;
import com.onetuks.xsd_util_back.document.DocumentDtos.VersionSummary;
import com.onetuks.xsd_util_back.xsd.diff.DiffResult;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

  private final DocumentService service;

  public DocumentController(DocumentService service) {
    this.service = service;
  }

  @GetMapping
  public List<Summary> list() {
    return service.list();
  }

  @PostMapping
  public ResponseEntity<Detail> create(@Valid @RequestBody SaveRequest req) {
    Detail created = service.create(req);
    return ResponseEntity.created(URI.create("/api/documents/" + created.id())).body(created);
  }

  @GetMapping("/{id}")
  public Detail get(@PathVariable Long id) {
    return service.get(id);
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

  @GetMapping("/{id}/versions")
  public List<VersionSummary> versions(@PathVariable Long id) {
    return service.versions(id);
  }

  @GetMapping("/{id}/versions/{versionNo}")
  public VersionDetail version(@PathVariable Long id, @PathVariable int versionNo) {
    return service.version(id, versionNo);
  }

  @GetMapping("/{id}/diff")
  public DiffResult diff(@PathVariable Long id, @RequestParam int from, @RequestParam int to) {
    return service.diff(id, from, to);
  }
}

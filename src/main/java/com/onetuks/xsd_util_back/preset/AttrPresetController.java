package com.onetuks.xsd_util_back.preset;

import com.onetuks.xsd_util_back.preset.AttrPresetDtos.Response;
import com.onetuks.xsd_util_back.preset.AttrPresetDtos.SaveRequest;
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
@RequestMapping("/api/attr-presets")
public class AttrPresetController {

  private final AttrPresetService service;

  public AttrPresetController(AttrPresetService service) {
    this.service = service;
  }

  @GetMapping
  public List<Response> list() {
    return service.list();
  }

  @PostMapping
  public ResponseEntity<Response> create(@Valid @RequestBody SaveRequest req) {
    Response created = service.create(req);
    return ResponseEntity.created(URI.create("/api/attr-presets/" + created.id())).body(created);
  }

  @PutMapping("/{id}")
  public Response update(@PathVariable Long id, @Valid @RequestBody SaveRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}

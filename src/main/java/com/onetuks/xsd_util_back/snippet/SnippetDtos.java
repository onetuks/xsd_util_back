package com.onetuks.xsd_util_back.snippet;

import com.onetuks.xsd_util_back.model.FieldNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class SnippetDtos {

  private SnippetDtos() {}

  public record SaveRequest(
      @NotBlank @Size(max = 200) String title,
      @Size(max = 1000) String description,
      @NotEmpty List<@Valid FieldNode> nodes) {}

  public record Summary(Long id, String title, String description, int fieldCount, Instant updatedAt) {}

  public record Detail(
      Long id, String title, String description, List<FieldNode> nodes, int fieldCount, Instant updatedAt) {}
}

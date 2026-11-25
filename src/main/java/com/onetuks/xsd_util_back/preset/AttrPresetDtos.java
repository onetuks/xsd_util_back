package com.onetuks.xsd_util_back.preset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AttrPresetDtos {

  private AttrPresetDtos() {}

  public record SaveRequest(
      @NotBlank @Size(max = 100) @Pattern(regexp = "[A-Za-z_][A-Za-z0-9_.-]*", message = "XML 속성명 형식이 아닙니다")
      String name,
      @NotNull @Size(max = 200) String value,
      @Size(max = 300) String description,
      Integer sortOrder) {}

  public record Response(Long id, String name, String value, String description, int sortOrder) {

    static Response of(AttrPresetEntity e) {
      return new Response(e.getId(), e.getName(), e.getValue(), e.getDescription(), e.getSortOrder());
    }
  }
}

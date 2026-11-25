package com.onetuks.xsd_util_back.document;

import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.model.FieldNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/** 문서 API 요청/응답 모델. */
public final class DocumentDtos {

  private DocumentDtos() {}

  /** 생성·수정 요청. 수정 시에는 lockVersion 을 받은 그대로 보내야 합니다. */
  public record SaveRequest(
      @NotBlank @Size(max = 200) String name,
      @NotNull @Size(max = 500) String namespace,
      @NotNull @Pattern(regexp = "DT|MT") String output,
      @NotNull @Valid FieldNode root,
      Long lockVersion,
      @Size(max = 500) String message) {

    public String namespaceOrEmpty() {
      return namespace == null ? "" : namespace.trim();
    }
  }

  public record Summary(
      Long id,
      String name,
      String namespace,
      String output,
      int fieldCount,
      int latestVersionNo,
      Instant updatedAt) {

    static Summary of(XsdDocumentEntity e) {
      return new Summary(e.getId(), e.getName(), e.getNamespace(), e.getOutput(), e.getFieldCount(),
          e.getLatestVersionNo(), e.getUpdatedAt());
    }
  }

  public record Detail(
      Long id,
      String name,
      String namespace,
      String output,
      FieldNode root,
      int fieldCount,
      int latestVersionNo,
      Long lockVersion,
      Instant createdAt,
      Instant updatedAt) {}

  public record VersionSummary(int versionNo, String message, int fieldCount, Instant createdAt) {

    static VersionSummary of(DocumentVersionEntity v) {
      return new VersionSummary(v.getVersionNo(), v.getMessage(), v.getFieldCount(), v.getCreatedAt());
    }
  }

  public record VersionDetail(
      int versionNo, String message, Instant createdAt, DocumentContent content) {}
}

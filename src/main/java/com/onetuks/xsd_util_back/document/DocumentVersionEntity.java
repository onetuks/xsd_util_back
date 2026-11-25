package com.onetuks.xsd_util_back.document;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** 저장할 때마다 남기는 문서 스냅샷. Diff 의 비교 대상입니다. */
@Entity
@Table(
    name = "xsd_document_version",
    uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "version_no"}),
    indexes = @Index(columnList = "document_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentVersionEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "document_id", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private XsdDocumentEntity document;

  @Column(name = "version_no", nullable = false)
  private int versionNo;

  @Column(length = 500)
  private String message;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(nullable = false, length = 500)
  private String namespace;

  @Column(nullable = false, length = 2)
  private String output;

  @Lob
  @Column(nullable = false)
  private String rootJson;

  @Column(nullable = false)
  private int fieldCount;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  public DocumentVersionEntity(XsdDocumentEntity document, int versionNo, String message) {
    this.document = document;
    this.versionNo = versionNo;
    this.message = message;
    this.name = document.getName();
    this.namespace = document.getNamespace();
    this.output = document.getOutput();
    this.rootJson = document.getRootJson();
    this.fieldCount = document.getFieldCount();
  }
}

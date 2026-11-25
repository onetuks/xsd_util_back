package com.onetuks.xsd_util_back.document;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** 저장된 XSD 문서 (최신 내용). 과거 내용은 {@link DocumentVersionEntity}. */
@Entity
@Table(name = "xsd_document")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class XsdDocumentEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(nullable = false, length = 500)
  private String namespace;

  @Column(nullable = false, length = 2)
  private String output;

  /** 루트 노드 트리(JSON). */
  @Lob
  @Column(nullable = false)
  private String rootJson;

  @Column(nullable = false)
  private int fieldCount;

  /** 마지막으로 만든 버전 번호 (1부터). */
  @Column(nullable = false)
  private int latestVersionNo;

  /** 동시 저장 충돌 감지용. 클라이언트가 받은 값을 그대로 돌려보내야 저장됩니다. */
  @Version
  private Long lockVersion;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private Instant updatedAt;

  public XsdDocumentEntity(String name, String namespace, String output, String rootJson, int fieldCount) {
    this.name = name;
    this.namespace = namespace;
    this.output = output;
    this.rootJson = rootJson;
    this.fieldCount = fieldCount;
    this.latestVersionNo = 0;
  }

  public void update(String name, String namespace, String output, String rootJson, int fieldCount) {
    this.name = name;
    this.namespace = namespace;
    this.output = output;
    this.rootJson = rootJson;
    this.fieldCount = fieldCount;
  }

  public boolean sameContent(String name, String namespace, String output, String rootJson) {
    return this.name.equals(name)
        && this.namespace.equals(namespace)
        && this.output.equals(output)
        && this.rootJson.equals(rootJson);
  }

  public int nextVersionNo() {
    this.latestVersionNo += 1;
    return this.latestVersionNo;
  }
}

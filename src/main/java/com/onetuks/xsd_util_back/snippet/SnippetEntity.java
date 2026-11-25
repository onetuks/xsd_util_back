package com.onetuks.xsd_util_back.snippet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** 자주 쓰는 필드 구조 (예: 공통 Header, 리턴 메시지). */
@Entity
@Table(name = "snippet")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SnippetEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 200)
  private String title;

  @Column(length = 1000)
  private String description;

  /** 최상위 노드 목록(JSON). */
  @Lob
  @Column(nullable = false)
  private String nodesJson;

  @Column(nullable = false)
  private int fieldCount;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private Instant updatedAt;

  public SnippetEntity(String title, String description, String nodesJson, int fieldCount) {
    update(title, description, nodesJson, fieldCount);
  }

  public void update(String title, String description, String nodesJson, int fieldCount) {
    this.title = title;
    this.description = description;
    this.nodesJson = nodesJson;
    this.fieldCount = fieldCount;
  }
}

package com.onetuks.xsd_util_back.preset;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** JDBC 속성 프리셋 (예: hasQuot="No"). */
@Entity
@Table(name = "attr_preset")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AttrPresetEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String name;

  /** "value" 는 H2 2.x 예약어라 컬럼명을 따로 지정합니다. */
  @Column(name = "preset_value", nullable = false, length = 200)
  private String value;

  @Column(length = 300)
  private String description;

  @Column(nullable = false)
  private int sortOrder;

  public AttrPresetEntity(String name, String value, String description, int sortOrder) {
    update(name, value, description, sortOrder);
  }

  public void update(String name, String value, String description, int sortOrder) {
    this.name = name;
    this.value = value;
    this.description = description;
    this.sortOrder = sortOrder;
  }
}

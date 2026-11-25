package com.onetuks.xsd_util_back.model;

/**
 * 필드 속성 (예: JDBC 의 hasQuot="No").
 *
 * @param name  속성명
 * @param value 속성값
 * @param mode  XSD 출력 방식: declare(선언만) | fixed | default
 */
public record FieldAttr(String name, String value, String mode) {

  public static final String MODE_DECLARE = "declare";
  public static final String MODE_FIXED = "fixed";
  public static final String MODE_DEFAULT = "default";
}

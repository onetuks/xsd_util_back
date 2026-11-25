package com.onetuks.xsd_util_back.model;

/**
 * 편집 문서의 내용. 프론트엔드의 XsdDocument 와 같은 모양입니다.
 *
 * @param name      기본 이름 (예: ORDER_IF → DT_ORDER_IF / MT_ORDER_IF)
 * @param namespace targetNamespace
 * @param output    DT | MT
 * @param root      루트 노드 (자식이 레벨 1 필드)
 */
public record DocumentContent(String name, String namespace, String output, FieldNode root) {

  public static final String OUTPUT_DT = "DT";
  public static final String OUTPUT_MT = "MT";
}

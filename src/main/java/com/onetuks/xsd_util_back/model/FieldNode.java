package com.onetuks.xsd_util_back.model;

import java.util.List;

/**
 * 트리 그리드의 노드 하나. 프론트엔드 src/core/types.ts 의 FieldNode 와 같은 모양입니다.
 *
 * @param id        노드 id (프론트에서 생성, 버전 간 비교 기준)
 * @param name      필드명 (루트는 비어 있고 문서 이름으로 DT_/MT_ 이름을 만듭니다)
 * @param occ       0..1 | 1..1 | 0..unbounded | 1..unbounded
 * @param desc      description (xsd:documentation)
 * @param attrs     속성 목록
 * @param children  하위 필드
 * @param collapsed 화면에서 접힘 여부 (XSD 와 무관)
 */
public record FieldNode(
    String id,
    String name,
    String occ,
    String desc,
    List<FieldAttr> attrs,
    List<FieldNode> children,
    boolean collapsed) {

  public static final String ROOT_ID = "root";

  public FieldNode {
    name = name == null ? "" : name;
    occ = occ == null ? "0..1" : occ;
    desc = desc == null ? "" : desc;
    attrs = attrs == null ? List.of() : List.copyOf(attrs);
    children = children == null ? List.of() : List.copyOf(children);
  }

  /** 자기 자신을 제외한 하위 노드 수. */
  public int countDescendants() {
    int count = 0;
    for (FieldNode child : children) {
      count += 1 + child.countDescendants();
    }
    return count;
  }
}

package com.onetuks.xsd_util_back.xsd;

import com.onetuks.xsd_util_back.model.FieldAttr;
import com.onetuks.xsd_util_back.model.FieldNode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** 테스트용: 트리를 비교하기 쉬운 문자열 목록으로 펼칩니다. 예: "1 HEADER 0..1", "2 NO 0..1" */
public final class TreeDump {

  private TreeDump() {}

  public static List<String> lines(FieldNode root) {
    List<String> out = new ArrayList<>();
    walk(root, 0, out);
    return out;
  }

  private static void walk(FieldNode node, int level, List<String> out) {
    for (FieldNode child : node.children()) {
      StringBuilder sb = new StringBuilder().append(level + 1).append(' ').append(child.name()).append(' ')
          .append(child.occ());
      if (!child.desc().isEmpty()) {
        sb.append(" desc=").append(child.desc());
      }
      if (!child.attrs().isEmpty()) {
        sb.append(" attrs=").append(child.attrs().stream().map(TreeDump::attr).collect(Collectors.joining(",")));
      }
      out.add(sb.toString());
      walk(child, level + 1, out);
    }
  }

  private static String attr(FieldAttr a) {
    return a.name() + "=" + a.value() + "(" + a.mode() + ")";
  }
}

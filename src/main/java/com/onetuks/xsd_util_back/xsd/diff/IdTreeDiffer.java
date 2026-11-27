package com.onetuks.xsd_util_back.xsd.diff;

import com.onetuks.xsd_util_back.model.FieldAttr;
import com.onetuks.xsd_util_back.model.FieldNode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 노드 id 기준 트리 비교. 규칙은 {@link TreeDiffer} 주석 참고.
 *
 * <ol>
 *   <li>두 트리를 각각 id → (노드, 부모 id, 경로) 색인으로 펼칩니다.</li>
 *   <li>after 의 문서 순서대로 돌며 추가/이동/값 변경을, before 에만 있는 노드는 삭제로 보고합니다.</li>
 *   <li>이동 판정: 부모가 바뀌면 이동. 부모가 같으면, 양쪽에 모두 있는 형제들의 상대 순서에서
 *       최장 증가 부분수열(LIS)에 들지 못한 노드만 이동으로 봅니다. 앞에 추가·삭제가 있어 index 가
 *       밀린 것은 상대 순서가 그대로라 이동이 아닙니다.</li>
 * </ol>
 */
@Component
public class IdTreeDiffer implements TreeDiffer {

  private static final Map<ChangeType, String> LABELS = new EnumMap<>(Map.of(
      ChangeType.ADDED, "추가",
      ChangeType.REMOVED, "삭제",
      ChangeType.MOVED, "이동",
      ChangeType.RENAMED, "이름 변경",
      ChangeType.OCCURRENCE_CHANGED, "Occurrence 변경",
      ChangeType.DESCRIPTION_CHANGED, "설명 변경",
      ChangeType.ATTRIBUTES_CHANGED, "속성 변경"));

  /** 색인 항목: 노드, 부모 id(루트는 null), 루트 아래부터의 이름 경로. */
  private record Located(FieldNode node, String parentId, String path) {}

  @Override
  public DiffResult diff(FieldNode before, FieldNode after) {
    Map<String, Located> old = index(before);
    Map<String, Located> now = index(after);
    Set<String> moved = movedIds(old, now);

    List<Change> changes = new ArrayList<>();

    // 루트는 description 만 비교
    if (!before.desc().equals(after.desc())) {
      changes.add(new Change(ChangeType.DESCRIPTION_CHANGED, FieldNode.ROOT_ID, "", before.desc(), after.desc()));
    }

    for (Located cur : now.values()) {
      FieldNode n = cur.node();
      if (n.id().equals(FieldNode.ROOT_ID)) {
        continue;
      }
      Located prev = old.get(n.id());
      if (prev == null) {
        changes.add(new Change(ChangeType.ADDED, n.id(), cur.path(), null, null));
        continue;
      }
      FieldNode o = prev.node();
      if (moved.contains(n.id())) {
        changes.add(new Change(ChangeType.MOVED, n.id(), cur.path(), prev.path(), cur.path()));
      }
      if (!o.name().equals(n.name())) {
        changes.add(new Change(ChangeType.RENAMED, n.id(), cur.path(), o.name(), n.name()));
      }
      if (!o.occ().equals(n.occ())) {
        changes.add(new Change(ChangeType.OCCURRENCE_CHANGED, n.id(), cur.path(), o.occ(), n.occ()));
      }
      if (!o.desc().equals(n.desc())) {
        changes.add(new Change(ChangeType.DESCRIPTION_CHANGED, n.id(), cur.path(), o.desc(), n.desc()));
      }
      String oldAttrs = attrs(o);
      String newAttrs = attrs(n);
      if (!oldAttrs.equals(newAttrs)) {
        changes.add(new Change(ChangeType.ATTRIBUTES_CHANGED, n.id(), cur.path(), oldAttrs, newAttrs));
      }
    }

    // 삭제는 맨 뒤에 before 문서 순서로
    for (Located prev : old.values()) {
      String id = prev.node().id();
      if (!id.equals(FieldNode.ROOT_ID) && !now.containsKey(id)) {
        changes.add(new Change(ChangeType.REMOVED, id, prev.path(), null, null));
      }
    }

    Map<ChangeType, Integer> counts = new EnumMap<>(ChangeType.class);
    changes.forEach(c -> counts.merge(c.type(), 1, Integer::sum));
    return new DiffResult(List.copyOf(changes), counts, summary(counts));
  }

  // ------------------------------------------------------------------ move detection

  private static Set<String> movedIds(Map<String, Located> old, Map<String, Located> now) {
    Set<String> moved = new HashSet<>();

    // 1) 부모가 바뀐 노드
    for (Located cur : now.values()) {
      Located prev = old.get(cur.node().id());
      if (prev != null && !Objects.equals(prev.parentId(), cur.parentId())) {
        moved.add(cur.node().id());
      }
    }

    // 2) 부모는 같지만 형제 사이 상대 순서가 바뀐 노드
    for (Located cur : now.values()) {
      Located prev = old.get(cur.node().id());
      if (prev == null) {
        continue;
      }
      String parentId = cur.node().id();
      // after 순서의 형제 중, before 에서도 같은 부모 아래 있던 것
      List<String> afterOrder = cur.node().children().stream()
          .map(FieldNode::id)
          .filter(id -> old.containsKey(id) && parentId.equals(old.get(id).parentId()))
          .toList();
      if (afterOrder.size() < 2) {
        continue;
      }
      List<String> beforeOrder = prev.node().children().stream()
          .map(FieldNode::id)
          .filter(afterOrder::contains)
          .toList();
      int[] positions = afterOrder.stream().mapToInt(beforeOrder::indexOf).toArray();
      Set<Integer> stay = longestIncreasing(positions);
      for (int i = 0; i < positions.length; i++) {
        if (!stay.contains(i)) {
          moved.add(afterOrder.get(i));
        }
      }
    }
    return moved;
  }

  /** 최장 증가 부분수열의 인덱스 집합. 형제 수가 작아서 O(n²) 로 충분합니다. */
  private static Set<Integer> longestIncreasing(int[] a) {
    int n = a.length;
    int[] length = new int[n];
    int[] prev = new int[n];
    int best = 0;
    for (int i = 0; i < n; i++) {
      length[i] = 1;
      prev[i] = -1;
      for (int j = 0; j < i; j++) {
        if (a[j] < a[i] && length[j] + 1 > length[i]) {
          length[i] = length[j] + 1;
          prev[i] = j;
        }
      }
      if (length[i] > length[best]) {
        best = i;
      }
    }
    Set<Integer> result = new HashSet<>();
    for (int i = best; i >= 0; i = prev[i]) {
      result.add(i);
    }
    return result;
  }

  // ------------------------------------------------------------------ helpers

  /** id → 위치. LinkedHashMap 이라 순회 순서 = 문서 순서. */
  private static Map<String, Located> index(FieldNode root) {
    Map<String, Located> map = new LinkedHashMap<>();
    walk(root, null, "", map);
    return map;
  }

  private static void walk(FieldNode node, String parentId, String parentPath, Map<String, Located> out) {
    String path = parentId == null ? "" : parentPath.isEmpty() ? node.name() : parentPath + "/" + node.name();
    out.put(node.id(), new Located(node, parentId, path));
    for (FieldNode child : node.children()) {
      walk(child, node.id(), path, out);
    }
  }

  /** "hasQuot=No(fixed), isInput=true(default)" — name 순 정렬. 속성이 없으면 "". */
  private static String attrs(FieldNode node) {
    return node.attrs().stream()
        .sorted(Comparator.comparing(FieldAttr::name))
        .map(a -> a.name() + "=" + a.value() + "(" + a.mode() + ")")
        .collect(Collectors.joining(", "));
  }

  private static String summary(Map<ChangeType, Integer> counts) {
    if (counts.isEmpty()) {
      return "변경 없음";
    }
    return counts.entrySet().stream() // EnumMap → ChangeType 선언 순서 = 요약 순서
        .map(e -> LABELS.get(e.getKey()) + " " + e.getValue())
        .collect(Collectors.joining(" · "));
  }
}

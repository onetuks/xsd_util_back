package com.onetuks.xsd_util_back.xsd.diff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.onetuks.xsd_util_back.model.FieldAttr;
import com.onetuks.xsd_util_back.model.FieldNode;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** [연습 과제 2] 규칙은 TreeDiffer 주석 참고. 실행: ./gradlew practiceTest */
@Tag("practice")
class TreeDifferSpecTest {

  private final TreeDiffer differ = new IdTreeDiffer();

  // ------------------------------------------------------------ helpers
  private static FieldNode n(String id, String name, FieldNode... children) {
    return new FieldNode(id, name, "0..1", "", List.of(), List.of(children), false);
  }

  private static FieldNode root(FieldNode... children) {
    return new FieldNode(FieldNode.ROOT_ID, "", "1..1", "", List.of(), List.of(children), false);
  }

  private static FieldNode with(FieldNode n, String occ, String desc, List<FieldAttr> attrs) {
    return new FieldNode(n.id(), n.name(), occ, desc, attrs, n.children(), n.collapsed());
  }

  private static Change only(DiffResult r, ChangeType type) {
    List<Change> found = r.changes().stream().filter(c -> c.type() == type).toList();
    assertEquals(1, found.size(), "expected exactly one " + type + " in " + r.changes());
    return found.get(0);
  }

  private static long count(DiffResult r, ChangeType type) {
    return r.changes().stream().filter(c -> c.type() == type).count();
  }

  // ------------------------------------------------------------ tests
  @Test
  void 같으면_변경_없음() {
    FieldNode t = root(n("h", "HEADER", n("a", "A")), n("b", "B"));
    DiffResult r = differ.diff(t, t);
    assertTrue(r.changes().isEmpty());
    assertTrue(r.counts().isEmpty());
    assertEquals("변경 없음", r.summary());
  }

  @Test
  void 추가된_노드는_하위까지_각각_ADDED() {
    DiffResult r = differ.diff(
        root(n("a", "A")),
        root(n("a", "A"), n("x", "X", n("y", "Y"))));

    assertEquals(2, r.changes().size());
    assertEquals(Map.of(ChangeType.ADDED, 2), r.counts());
    assertTrue(r.changes().stream().anyMatch(c -> c.nodeId().equals("x") && c.path().equals("X")));
    assertTrue(r.changes().stream().anyMatch(c -> c.nodeId().equals("y") && c.path().equals("X/Y")));
    assertEquals("추가 2", r.summary());
  }

  @Test
  void 삭제된_노드는_before_경로로_REMOVED() {
    DiffResult r = differ.diff(
        root(n("h", "HEADER", n("a", "A")), n("b", "B")),
        root(n("h", "HEADER"), n("b", "B")));

    Change c = only(r, ChangeType.REMOVED);
    assertEquals("a", c.nodeId());
    assertEquals("HEADER/A", c.path());
    assertEquals("삭제 1", r.summary());
  }

  @Test
  void 이름_변경() {
    DiffResult r = differ.diff(root(n("a", "MATNR")), root(n("a", "MATERIAL")));
    Change c = only(r, ChangeType.RENAMED);
    assertEquals("MATERIAL", c.path());
    assertEquals("MATNR", c.before());
    assertEquals("MATERIAL", c.after());
  }

  @Test
  void occurrence_설명_속성_변경을_각각_보고() {
    FieldNode before = n("a", "QTY");
    FieldNode after = with(before, "0..unbounded", "수량",
        List.of(new FieldAttr("isInput", "true", "default"), new FieldAttr("hasQuot", "No", "fixed")));
    DiffResult r = differ.diff(root(before), root(after));

    Change occ = only(r, ChangeType.OCCURRENCE_CHANGED);
    assertEquals("0..1", occ.before());
    assertEquals("0..unbounded", occ.after());

    Change desc = only(r, ChangeType.DESCRIPTION_CHANGED);
    assertEquals("", desc.before());
    assertEquals("수량", desc.after());

    Change attrs = only(r, ChangeType.ATTRIBUTES_CHANGED);
    assertEquals("", attrs.before());
    assertEquals("hasQuot=No(fixed), isInput=true(default)", attrs.after());

    assertEquals("Occurrence 변경 1 · 설명 변경 1 · 속성 변경 1", r.summary());
  }

  @Test
  void 속성_모드만_바뀌어도_변경() {
    FieldNode a = with(n("a", "A"), "0..1", "", List.of(new FieldAttr("hasQuot", "No", "fixed")));
    FieldNode b = with(n("a", "A"), "0..1", "", List.of(new FieldAttr("hasQuot", "No", "default")));
    DiffResult r = differ.diff(root(a), root(b));
    Change c = only(r, ChangeType.ATTRIBUTES_CHANGED);
    assertEquals("hasQuot=No(fixed)", c.before());
    assertEquals("hasQuot=No(default)", c.after());
  }

  @Test
  void 다른_부모로_옮기면_MOVED() {
    DiffResult r = differ.diff(
        root(n("h", "HEADER"), n("b", "B")),
        root(n("h", "HEADER", n("b", "B"))));

    Change c = only(r, ChangeType.MOVED);
    assertEquals("b", c.nodeId());
    assertEquals("HEADER/B", c.path());
    assertEquals("B", c.before());
    assertEquals("HEADER/B", c.after());
    assertEquals(1, r.changes().size());
  }

  @Test
  void 앞에_추가되어_밀린_것은_이동이_아니다() {
    DiffResult r = differ.diff(
        root(n("a", "A"), n("b", "B")),
        root(n("new", "NEW"), n("a", "A"), n("b", "B")));

    assertEquals(0, count(r, ChangeType.MOVED));
    assertEquals(1, count(r, ChangeType.ADDED));
  }

  @Test
  void 형제_순서를_바꾸면_MOVED가_있다() {
    DiffResult r = differ.diff(
        root(n("a", "A"), n("b", "B"), n("c", "C")),
        root(n("c", "C"), n("a", "A"), n("b", "B")));

    assertTrue(count(r, ChangeType.MOVED) >= 1);
    assertEquals(0, count(r, ChangeType.ADDED));
    assertEquals(0, count(r, ChangeType.REMOVED));
  }

  @Test
  void 이동과_이름변경이_함께() {
    DiffResult r = differ.diff(
        root(n("h", "HEADER"), n("b", "B")),
        root(n("h", "HEADER", n("b", "B2"))));
    assertEquals(1, count(r, ChangeType.MOVED));
    assertEquals(1, count(r, ChangeType.RENAMED));
  }

  @Test
  void 루트_설명_변경() {
    FieldNode before = root(n("a", "A"));
    FieldNode after = new FieldNode("root", "", "1..1", "주문 인터페이스", List.of(), before.children(), false);
    Change c = only(differ.diff(before, after), ChangeType.DESCRIPTION_CHANGED);
    assertEquals("root", c.nodeId());
    assertEquals("", c.path());
  }

  @Test
  void 요약은_정해진_순서() {
    DiffResult r = differ.diff(
        root(n("h", "HEADER"), n("b", "B"), n("old", "OLD")),
        root(n("h", "HEADER", n("b", "B")), n("x", "X"), n("y", "Y")));

    assertEquals("추가 2 · 삭제 1 · 이동 1", r.summary());
    assertFalse(r.counts().containsKey(ChangeType.RENAMED));
  }
}

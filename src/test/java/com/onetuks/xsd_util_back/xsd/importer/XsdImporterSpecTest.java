package com.onetuks.xsd_util_back.xsd.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.model.FieldNode;
import com.onetuks.xsd_util_back.xsd.TreeDump;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** [연습 과제 1] 규칙은 XsdImporter 주석 참고. 실행: ./gradlew practiceTest */
@Tag("practice")
class XsdImporterSpecTest {

  private final XsdImporter importer = new DomXsdImporter();

  @Test
  void 우리_도구가_만든_MT_XSD를_그대로_되돌린다() {
    DocumentContent doc = importer.importXsd(read("generated-mt.xsd"));

    assertEquals("ORD", doc.name());
    assertEquals("urn:x", doc.namespace());
    assertEquals("MT", doc.output());
    assertEquals("root", doc.root().id());
    assertEquals("주문", doc.root().desc());
    assertEquals(List.of(
        "1 HEADER 0..1 attrs=action=(declare)",
        "2 NO 0..1",
        "1 MATNR 0..1 desc=자재번호 attrs=hasQuot=No(fixed),isInput=true(default)"
    ), TreeDump.lines(doc.root()));
  }

  @Test
  void element가_없으면_DT이고_occurrence를_변환한다() {
    DocumentContent doc = importer.importXsd(read("dt-only.xsd"));

    assertEquals("SIMPLE", doc.name());
    assertEquals("", doc.namespace());
    assertEquals("DT", doc.output());
    assertEquals(List.of(
        "1 A 1..1",
        "1 B 1..unbounded",
        "1 C 0..unbounded"
    ), TreeDump.lines(doc.root()));
  }

  @Test
  void ESR식_named_type_참조를_인라인으로_펼치고_appinfo는_무시한다() {
    DocumentContent doc = importer.importXsd(read("esr-style.xsd"));

    assertEquals("ORDER", doc.name());
    assertEquals("urn:inspien:test", doc.namespace());
    assertEquals("MT", doc.output());
    assertEquals("", doc.root().desc());
    assertEquals(List.of(
        "1 HEADER 0..1",
        "2 DOC_NO 0..1",
        "2 DOC_DATE 0..1",
        "1 ITEM 0..unbounded",
        "2 MATNR 1..1 desc=자재번호"
    ), TreeDump.lines(doc.root()));
  }

  @Test
  void 노드_id는_비어있지_않고_서로_다르다() {
    DocumentContent doc = importer.importXsd(read("esr-style.xsd"));
    Set<String> ids = new HashSet<>();
    collectIds(doc.root(), ids);
    assertEquals(6, ids.size());
    assertTrue(ids.contains("root"));
  }

  @Test
  void XML이_아니면_예외() {
    XsdImportException e = assertThrows(XsdImportException.class, () -> importer.importXsd("not xml"));
    assertNotNull(e.getMessage());
  }

  @Test
  void schema가_아니면_예외() {
    assertThrows(XsdImportException.class, () -> importer.importXsd("<order><no>1</no></order>"));
  }

  @Test
  void complexType이_없으면_예외() {
    assertThrows(XsdImportException.class, () -> importer.importXsd(
        "<xsd:schema xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"/>"));
  }

  @Test
  void 외부_엔티티는_읽지_않는다() {
    String xxe = """
        <?xml version="1.0"?>
        <!DOCTYPE x [<!ENTITY ext SYSTEM "file:///etc/passwd">]>
        <xsd:schema xmlns:xsd="http://www.w3.org/2001/XMLSchema">
          <xsd:complexType name="DT_X"><xsd:sequence>
            <xsd:element name="A" type="xsd:string"><xsd:annotation><xsd:documentation>&ext;</xsd:documentation></xsd:annotation></xsd:element>
          </xsd:sequence></xsd:complexType>
        </xsd:schema>
        """;
    assertThrows(XsdImportException.class, () -> importer.importXsd(xxe));
  }

  private static void collectIds(FieldNode node, Set<String> ids) {
    assertNotNull(node.id());
    assertTrue(!node.id().isBlank());
    ids.add(node.id());
    node.children().forEach(c -> collectIds(c, ids));
  }

  private static String read(String name) {
    try (InputStream in = XsdImporterSpecTest.class.getResourceAsStream("/xsd/" + name)) {
      if (in == null) {
        throw new IllegalStateException("fixture not found: " + name);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}

package com.onetuks.xsd_util_back.xsd.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.xsd.TreeDump;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 명세(XsdImporterSpecTest) 밖의 엣지 케이스. 모범답안이 추가로 처리하는 것들. */
@Tag("practice")
class ModelAnswerExtraTest {

  private final XsdImporter importer = new DomXsdImporter();

  private static String schema(String body) {
    return """
        <xsd:schema xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:p1="urn:t" targetNamespace="urn:t">
        %s
        </xsd:schema>
        """.formatted(body);
  }

  @Test
  void named_simpleType_참조는_리프() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:complexType name="DT_A"><xsd:sequence>
          <xsd:element name="CODE" type="p1:DT_CHAR10" minOccurs="0"/>
        </xsd:sequence></xsd:complexType>
        <xsd:simpleType name="DT_CHAR10"><xsd:restriction base="xsd:string"><xsd:maxLength value="10"/></xsd:restriction></xsd:simpleType>
        """));
    assertEquals(List.of("1 CODE 0..1"), TreeDump.lines(doc.root()));
  }

  @Test
  void 순환_참조는_예외() {
    XsdImportException e = assertThrows(XsdImportException.class, () -> importer.importXsd(schema("""
        <xsd:complexType name="DT_NODE"><xsd:sequence>
          <xsd:element name="CHILD" type="p1:DT_NODE" minOccurs="0"/>
        </xsd:sequence></xsd:complexType>
        """)));
    assertTrue(e.getMessage().contains("순환"));
  }

  @Test
  void 같은_타입을_형제가_두번_써도_순환이_아니다() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:complexType name="DT_A"><xsd:sequence>
          <xsd:element name="FROM" type="p1:DT_ADDR"/>
          <xsd:element name="TO" type="p1:DT_ADDR"/>
        </xsd:sequence></xsd:complexType>
        <xsd:complexType name="DT_ADDR"><xsd:sequence><xsd:element name="CITY" type="xsd:string"/></xsd:sequence></xsd:complexType>
        """));
    assertEquals(List.of("1 FROM 1..1", "2 CITY 1..1", "1 TO 1..1", "2 CITY 1..1"), TreeDump.lines(doc.root()));
  }

  @Test
  void element_ref는_펼치고_occ는_참조쪽() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:element name="MT_A" type="p1:DT_A"/>
        <xsd:element name="ITEM"><xsd:complexType><xsd:sequence><xsd:element name="NO" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element>
        <xsd:complexType name="DT_A"><xsd:sequence>
          <xsd:element ref="p1:ITEM" maxOccurs="unbounded"/>
        </xsd:sequence></xsd:complexType>
        """));
    assertEquals("A", doc.name());
    assertEquals(List.of("1 ITEM 1..unbounded", "2 NO 1..1"), TreeDump.lines(doc.root()));
  }

  @Test
  void complexContent_extension은_base_뒤에_확장() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:complexType name="DT_CHILD"><xsd:complexContent><xsd:extension base="p1:DT_BASE">
          <xsd:sequence><xsd:element name="EXTRA" type="xsd:string"/></xsd:sequence>
        </xsd:extension></xsd:complexContent></xsd:complexType>
        <xsd:complexType name="DT_BASE"><xsd:sequence><xsd:element name="ID" type="xsd:string"/></xsd:sequence></xsd:complexType>
        """));
    assertEquals("CHILD", doc.name());
    assertEquals(List.of("1 ID 1..1", "1 EXTRA 1..1"), TreeDump.lines(doc.root()));
  }

  @Test
  void choice와_중첩_sequence는_평탄화() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:complexType name="DT_A"><xsd:sequence>
          <xsd:choice><xsd:element name="X" type="xsd:string"/><xsd:element name="Y" type="xsd:string"/></xsd:choice>
          <xsd:sequence><xsd:element name="Z" type="xsd:string"/></xsd:sequence>
        </xsd:sequence></xsd:complexType>
        """));
    assertEquals(List.of("1 X 1..1", "1 Y 1..1", "1 Z 1..1"), TreeDump.lines(doc.root()));
  }

  @Test
  void 루트_element가_인라인_complexType이면_element_이름에서() {
    DocumentContent doc = importer.importXsd(schema("""
        <xsd:element name="MT_INLINE"><xsd:complexType><xsd:sequence><xsd:element name="A" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element>
        """));
    assertEquals("INLINE", doc.name());
    assertEquals("MT", doc.output());
  }

  @Test
  void 모르는_타입은_예외() {
    assertThrows(XsdImportException.class, () -> importer.importXsd(schema("""
        <xsd:complexType name="DT_A"><xsd:sequence><xsd:element name="A" type="p1:NOPE"/></xsd:sequence></xsd:complexType>
        """)));
  }
}

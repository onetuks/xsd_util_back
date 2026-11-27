package com.onetuks.xsd_util_back.xsd.importer;

import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.model.FieldAttr;
import com.onetuks.xsd_util_back.model.FieldNode;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

@Component
public class DomXsdImporter implements XsdImporter {

  static final String XS = XMLConstants.W3C_XML_SCHEMA_NS_URI;

  @Override
  public DocumentContent importXsd(String xsd) {
    if (xsd == null || xsd.isBlank()) {
      throw new XsdImportException("내용이 비어 있습니다");
    }
    Element schema = parse(xsd).getDocumentElement();
    if (!isXs(schema, "schema")) {
      throw new XsdImportException("xsd:schema 문서가 아닙니다 (루트: " + schema.getNodeName() + ")");
    }
    return new Conversion(schema).run();
  }

  // ------------------------------------------------------------------ parsing

  /** 경고는 무시하고 오류는 예외로 던집니다. */
  private static final ErrorHandler SILENT = new ErrorHandler() {
    @Override
    public void warning(SAXParseException e) {}

    @Override
    public void error(SAXParseException e) throws SAXException {
      throw e;
    }

    @Override
    public void fatalError(SAXParseException e) throws SAXException {
      throw e;
    }
  };

  /** XXE·외부 DTD/스키마 접근을 막은 파서. DOCTYPE 이 있으면 바로 거부합니다. */
  private static Document parse(String xml) {
    try {
      DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
      f.setNamespaceAware(true);
      f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
      f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
      f.setXIncludeAware(false);
      f.setExpandEntityReferences(false);
      DocumentBuilder builder = f.newDocumentBuilder();
      builder.setErrorHandler(SILENT); // 기본 핸들러의 stderr 출력("[Fatal Error] ...") 끄기
      return builder.parse(new InputSource(new StringReader(xml)));
    } catch (SAXException e) {
      throw new XsdImportException("XML 을 읽을 수 없습니다: " + e.getMessage(), e);
    } catch (ParserConfigurationException | IOException e) {
      throw new XsdImportException("XML 파서를 준비하지 못했습니다: " + e.getMessage(), e);
    }
  }

  // ------------------------------------------------------------------ one conversion

  /** 변환 한 번의 상태. 스레드 간에 공유되지 않습니다. */
  private static final class Conversion {

    private final Element schema;
    private final String targetNamespace;
    private final Map<String, Element> complexTypes = new HashMap<>();
    private final Map<String, Element> simpleTypes = new HashMap<>();
    private final Map<String, Element> elements = new HashMap<>();
    private final List<Element> elementOrder = new ArrayList<>();
    private final List<Element> complexTypeOrder = new ArrayList<>();
    /** 지금 펼치는 중인 named 타입/element 경로 (순환 검사용). */
    private final Set<String> expanding = new LinkedHashSet<>();
    private int seq;

    Conversion(Element schema) {
      this.schema = schema;
      this.targetNamespace = schema.getAttribute("targetNamespace");
      for (Element child : xsChildren(schema)) {
        String name = child.getAttribute("name");
        switch (child.getLocalName()) {
          case "complexType" -> {
            complexTypes.put(name, child);
            complexTypeOrder.add(child);
          }
          case "simpleType" -> simpleTypes.put(name, child);
          case "element" -> {
            elements.put(name, child);
            elementOrder.add(child);
          }
          default -> { /* import, include, annotation 등은 무시 */ }
        }
      }
    }

    DocumentContent run() {
      if (complexTypes.isEmpty() && elementOrder.stream().noneMatch(e -> firstXsChild(e, "complexType") != null)) {
        throw new XsdImportException("complexType 이 없습니다");
      }

      // MT: 첫 전역 element. DT: 첫 전역 complexType.
      Element topElement = elementOrder.isEmpty() ? null : elementOrder.get(0);
      Element rootType;
      String baseName;
      if (topElement != null) {
        Element inline = firstXsChild(topElement, "complexType");
        if (inline != null) {
          rootType = inline;
          baseName = stripPrefix(topElement.getAttribute("name"), "MT_");
        } else {
          String typeName = localName(topElement.getAttribute("type"));
          rootType = complexTypes.get(typeName);
          if (rootType == null) {
            throw new XsdImportException("루트 element 의 타입을 찾을 수 없습니다: " + topElement.getAttribute("type"));
          }
          baseName = stripPrefix(typeName, "DT_");
        }
      } else {
        rootType = complexTypeOrder.get(0);
        baseName = stripPrefix(rootType.getAttribute("name"), "DT_");
      }

      Content content = new Content();
      String rootTypeName = rootType.getAttribute("name");
      enter(rootTypeName.isEmpty() ? null : "type:" + rootTypeName);
      readComplexType(rootType, content);
      leave(rootTypeName.isEmpty() ? null : "type:" + rootTypeName);

      FieldNode root = new FieldNode(FieldNode.ROOT_ID, "", "1..1", documentation(rootType),
          content.attrs, content.children, false);
      return new DocumentContent(baseName, targetNamespace,
          topElement != null ? DocumentContent.OUTPUT_MT : DocumentContent.OUTPUT_DT, root);
    }

    // ---------------------------------------------------------------- tree building (DFS)

    /** sequence 안의 element 하나 → FieldNode. 자식을 먼저 만든 뒤 자신을 만듭니다(후위 순서). */
    private FieldNode element(Element el) {
      // ref="p1:OTHER" : 전역 element 를 펼치되, 개수(occ)는 참조하는 쪽 기준
      if (el.hasAttribute("ref")) {
        String refName = localName(el.getAttribute("ref"));
        Element target = elements.get(refName);
        if (target == null) {
          throw new XsdImportException("참조한 element 를 찾을 수 없습니다: " + el.getAttribute("ref"));
        }
        String key = "element:" + refName;
        enter(key);
        FieldNode resolved = element(target);
        leave(key);
        return new FieldNode(resolved.id(), resolved.name(), occurrence(el),
            documentation(el).isEmpty() ? resolved.desc() : documentation(el),
            resolved.attrs(), resolved.children(), false);
      }

      Content content = new Content();

      Element inline = firstXsChild(el, "complexType");
      if (inline != null) {
        readComplexType(inline, content);
      } else if (el.hasAttribute("type")) {
        readNamedType(el, el.getAttribute("type"), content);
      }
      // type 도 inline 도 없으면 xsd:anyType 리프로 취급

      String id = "n" + (++seq);
      return new FieldNode(id, el.getAttribute("name"), occurrence(el), documentation(el),
          content.attrs, content.children, false);
    }

    /** type="..." 해석: xsd 내장 / 전역 simpleType → 리프, 전역 complexType → 펼침. */
    private void readNamedType(Element context, String qname, Content into) {
      if (XS.equals(namespaceOf(context, qname))) {
        return; // xsd:string 등 내장 타입
      }
      String local = localName(qname);
      Element complex = complexTypes.get(local);
      if (complex != null) {
        String key = "type:" + local;
        enter(key);
        readComplexType(complex, into);
        leave(key);
        return;
      }
      if (simpleTypes.containsKey(local)) {
        return; // 길이 제한 등이 붙은 문자열 타입 → 리프
      }
      throw new XsdImportException("타입을 찾을 수 없습니다: " + qname);
    }

    /** complexType 하나를 읽어 children / attrs 를 채웁니다. 인라인과 named 타입이 같은 코드를 씁니다. */
    private void readComplexType(Element complexType, Content into) {
      for (Element c : xsChildren(complexType)) {
        switch (c.getLocalName()) {
          case "sequence", "choice", "all" -> readParticles(c, into);
          case "attribute" -> into.attrs.add(attribute(c));
          case "simpleContent" -> readContentDerivation(c, into, true);
          case "complexContent" -> readContentDerivation(c, into, false);
          default -> { /* annotation, anyAttribute 등 */ }
        }
      }
    }

    /** sequence / choice / all 안의 element 들 (중첩 그룹은 평탄화). */
    private void readParticles(Element group, Content into) {
      for (Element c : xsChildren(group)) {
        switch (c.getLocalName()) {
          case "element" -> into.children.add(element(c));
          case "sequence", "choice", "all" -> readParticles(c, into);
          default -> { /* any, group 등은 미지원 → 무시 */ }
        }
      }
    }

    /** simpleContent/extension(리프 + 속성) 또는 complexContent/extension(상속). */
    private void readContentDerivation(Element content, Content into, boolean simple) {
      for (Element derivation : xsChildren(content)) {
        String kind = derivation.getLocalName();
        if (!kind.equals("extension") && !kind.equals("restriction")) {
          continue;
        }
        if (!simple && derivation.hasAttribute("base")) {
          readNamedType(derivation, derivation.getAttribute("base"), into); // base 내용 먼저
        }
        readComplexType(derivation, into); // 확장 부분의 sequence / attribute
      }
    }

    // ---------------------------------------------------------------- cycle guard

    private void enter(String key) {
      if (key == null) {
        return;
      }
      if (!expanding.add(key)) {
        throw new XsdImportException("순환 참조가 있어 펼칠 수 없습니다: "
            + String.join(" → ", expanding) + " → " + key);
      }
    }

    private void leave(String key) {
      if (key != null) {
        expanding.remove(key);
      }
    }

    // ---------------------------------------------------------------- small helpers

    private String namespaceOf(Element context, String qname) {
      int i = qname.indexOf(':');
      String prefix = i < 0 ? null : qname.substring(0, i);
      String uri = context.lookupNamespaceURI(prefix);
      return uri != null ? uri : (prefix == null ? targetNamespace : null);
    }
  }

  /** 변환 중 모으는 자식·속성 목록. */
  private static final class Content {
    final List<FieldNode> children = new ArrayList<>();
    final List<FieldAttr> attrs = new ArrayList<>();
  }

  // ------------------------------------------------------------------ static helpers

  static String occurrence(Element el) {
    String min = el.hasAttribute("minOccurs") ? el.getAttribute("minOccurs").trim() : "1";
    String max = el.hasAttribute("maxOccurs") ? el.getAttribute("maxOccurs").trim() : "1";
    boolean optional = "0".equals(min);
    boolean many;
    if ("unbounded".equals(max)) {
      many = true;
    } else {
      try {
        many = Integer.parseInt(max) > 1;
      } catch (NumberFormatException e) {
        throw new XsdImportException("maxOccurs 값이 올바르지 않습니다: " + max);
      }
    }
    return (optional ? "0" : "1") + ".." + (many ? "unbounded" : "1");
  }

  static FieldAttr attribute(Element a) {
    String name = a.hasAttribute("name") ? a.getAttribute("name") : localName(a.getAttribute("ref"));
    if (a.hasAttribute("fixed")) {
      return new FieldAttr(name, a.getAttribute("fixed"), FieldAttr.MODE_FIXED);
    }
    if (a.hasAttribute("default")) {
      return new FieldAttr(name, a.getAttribute("default"), FieldAttr.MODE_DEFAULT);
    }
    return new FieldAttr(name, "", FieldAttr.MODE_DECLARE);
  }

  /** annotation/documentation 의 텍스트 (appinfo 는 무시). 여러 개면 줄바꿈으로 연결. */
  static String documentation(Element el) {
    Element annotation = firstXsChild(el, "annotation");
    if (annotation == null) {
      return "";
    }
    List<String> docs = new ArrayList<>();
    for (Element c : xsChildren(annotation)) {
      if (c.getLocalName().equals("documentation")) {
        String text = c.getTextContent().trim();
        if (!text.isEmpty()) {
          docs.add(text);
        }
      }
    }
    return String.join("\n", docs);
  }

  static List<Element> xsChildren(Element parent) {
    List<Element> out = new ArrayList<>();
    for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling()) {
      if (n instanceof Element e && XS.equals(e.getNamespaceURI())) {
        out.add(e);
      }
    }
    return out;
  }

  static Element firstXsChild(Element parent, String localName) {
    for (Element e : xsChildren(parent)) {
      if (e.getLocalName().equals(localName)) {
        return e;
      }
    }
    return null;
  }

  static boolean isXs(Element e, String localName) {
    return XS.equals(e.getNamespaceURI()) && localName.equals(e.getLocalName());
  }

  static String localName(String qname) {
    int i = qname.indexOf(':');
    return i < 0 ? qname : qname.substring(i + 1);
  }

  static String stripPrefix(String name, String prefix) {
    return name.startsWith(prefix) ? name.substring(prefix.length()) : name;
  }
}

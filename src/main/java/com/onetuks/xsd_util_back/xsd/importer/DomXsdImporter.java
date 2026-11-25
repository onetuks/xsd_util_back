package com.onetuks.xsd_util_back.xsd.importer;

import com.onetuks.xsd_util_back.model.DocumentContent;
import java.io.IOException;
import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * [연습 과제 1] 여기를 구현하세요. 규칙은 {@link XsdImporter} 주석에 있습니다.
 *
 * <p>힌트: {@code DocumentBuilderFactory} (setNamespaceAware(true), XXE 차단 설정 포함)로 DOM 을 만들고,
 * 최상위 complexType 들을 이름으로 먼저 모아 두면 type 참조를 펼치기 쉽습니다.
 */
@Component
public class DomXsdImporter implements XsdImporter {

  private final DocumentBuilderFactory factory;

  public DomXsdImporter() {
    this.factory = DocumentBuilderFactory.newInstance();

    try {
      this.factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      this.factory.setNamespaceAware(true);
      this.factory.setIgnoringComments(true);
      this.factory.setValidating(true);
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public DocumentContent importXsd(String xsd) {
    try {
      DocumentBuilder builder = factory.newDocumentBuilder();

      InputSource is = new InputSource(new StringReader(xsd));
      Document doc = builder.parse(is);
      doc.getDocumentElement().normalize();

      System.out.println("doc = " + doc);

      NodeList items = doc.getElementsByTagName("xsd:schema");
      for (int i = 0; i < items.getLength(); i ++) {
        Node item = items.item(i);
        System.out.println("item = " + item);
      }
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException(e);
    } catch (IOException | SAXException e) {
      throw new RuntimeException(e);
    }

    throw new UnsupportedOperationException("XSD 가져오기는 아직 구현되지 않았습니다 (연습 과제 1)");
  }
}

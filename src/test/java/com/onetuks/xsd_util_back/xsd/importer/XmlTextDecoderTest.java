package com.onetuks.xsd_util_back.xsd.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class XmlTextDecoderTest {

  private static final String BODY = "<a>자재번호</a>";

  @Test
  void 선언이_없으면_UTF8() {
    assertEquals(BODY, XmlTextDecoder.decode(BODY.getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  void UTF8_BOM은_제거() {
    byte[] utf8 = BODY.getBytes(StandardCharsets.UTF_8);
    byte[] withBom = new byte[utf8.length + 3];
    withBom[0] = (byte) 0xEF;
    withBom[1] = (byte) 0xBB;
    withBom[2] = (byte) 0xBF;
    System.arraycopy(utf8, 0, withBom, 3, utf8.length);
    assertEquals(BODY, XmlTextDecoder.decode(withBom));
  }

  @Test
  void UTF16_BOM() {
    assertEquals(BODY, XmlTextDecoder.decode(BODY.getBytes(StandardCharsets.UTF_16)));
  }

  @Test
  void 선언된_EUC_KR() {
    String xml = "<?xml version=\"1.0\" encoding=\"EUC-KR\"?>" + BODY;
    assertEquals(xml, XmlTextDecoder.decode(xml.getBytes(Charset.forName("EUC-KR"))));
  }

  @Test
  void 홑따옴표_선언() {
    String xml = "<?xml version='1.0' encoding='ms949'?>" + BODY;
    assertEquals(xml, XmlTextDecoder.decode(xml.getBytes(Charset.forName("MS949"))));
  }

  @Test
  void 모르는_인코딩은_예외() {
    byte[] bytes = "<?xml version=\"1.0\" encoding=\"NOPE-1\"?><a/>".getBytes(StandardCharsets.US_ASCII);
    assertThrows(XsdImportException.class, () -> XmlTextDecoder.decode(bytes));
  }
}

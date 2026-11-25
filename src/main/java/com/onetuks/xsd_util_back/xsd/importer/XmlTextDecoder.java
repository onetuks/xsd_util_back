package com.onetuks.xsd_util_back.xsd.importer;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 업로드된 XML 파일 바이트를 문자열로 바꿉니다.
 *
 * <p>BOM(UTF-8/UTF-16) → XML 선언의 encoding (예: EUC-KR) → 기본 UTF-8 순서로 판단합니다.
 */
public final class XmlTextDecoder {

  private static final Pattern DECLARED =
      Pattern.compile("^\\s*<\\?xml[^>]*?encoding\\s*=\\s*[\"']([A-Za-z0-9._:-]+)[\"']");

  private XmlTextDecoder() {}

  public static String decode(byte[] bytes) {
    if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
      return new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
    }
    if (bytes.length >= 2 && (((bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF)
        || ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE))) {
      return new String(bytes, StandardCharsets.UTF_16); // BOM 으로 바이트 순서 판단
    }
    String head = new String(bytes, 0, Math.min(bytes.length, 256), StandardCharsets.ISO_8859_1);
    Matcher m = DECLARED.matcher(head);
    Charset charset = StandardCharsets.UTF_8;
    if (m.find()) {
      try {
        charset = Charset.forName(m.group(1));
      } catch (IllegalArgumentException e) {
        throw new XsdImportException("지원하지 않는 인코딩입니다: " + m.group(1), e);
      }
    }
    return new String(bytes, charset);
  }
}

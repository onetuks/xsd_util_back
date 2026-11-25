package com.onetuks.xsd_util_back.xsd.importer;

import com.onetuks.xsd_util_back.model.DocumentContent;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
public class ImportController {

  private final XsdImporter importer;

  public ImportController(XsdImporter importer) {
    this.importer = importer;
  }

  /** 요청 본문 = XSD 텍스트. 저장하지 않고 변환 결과만 돌려줍니다. */
  @PostMapping(
      value = "/xsd",
      consumes = {MediaType.TEXT_PLAIN_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE})
  public DocumentContent importXsd(@RequestBody String xsd) {
    return importer.importXsd(xsd);
  }

  /**
   * XSD 파일 업로드 (multipart/form-data, 파트 이름 "file").
   * 파일 인코딩(BOM, XML 선언의 encoding)을 반영해 문자열로 바꾼 뒤 같은 변환기를 탑니다.
   */
  @PostMapping(value = "/xsd/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public DocumentContent importXsdFile(@RequestParam("file") MultipartFile file) throws IOException {
    if (file.isEmpty()) {
      throw new XsdImportException("빈 파일입니다");
    }
    return importer.importXsd(XmlTextDecoder.decode(file.getBytes()));
  }
}

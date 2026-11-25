package com.onetuks.xsd_util_back.api;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.model.FieldNode;
import com.onetuks.xsd_util_back.xsd.importer.XsdImporter;
import java.nio.charset.Charset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** 가져오기 API 의 입출력만 확인합니다 (실제 변환은 연습 과제라 목으로 대체). */
@SpringBootTest
class ImportApiTest extends ApiTestSupport {

  @MockitoBean
  private XsdImporter importer;

  private static final String XSD = """
      <?xml version="1.0" encoding="EUC-KR"?>
      <xsd:schema xmlns:xsd="http://www.w3.org/2001/XMLSchema"><!-- 한글 주석 --></xsd:schema>
      """;

  @BeforeEach
  void stub() {
    FieldNode root = new FieldNode("root", "", "1..1", "", List.of(), List.of(), false);
    when(importer.importXsd(anyString())).thenReturn(new DocumentContent("ORDER", "urn:x", "MT", root));
  }

  @Test
  void 텍스트로_가져오기() throws Exception {
    mvc.perform(post("/api/import/xsd").contentType(MediaType.TEXT_PLAIN).content("<xsd:schema/>"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("ORDER"))
        .andExpect(jsonPath("$.output").value("MT"));
    verify(importer).importXsd("<xsd:schema/>");
  }

  @Test
  void 파일로_가져오면_선언된_인코딩으로_읽는다() throws Exception {
    MockMultipartFile file = new MockMultipartFile(
        "file", "order.xsd", "application/xml", XSD.getBytes(Charset.forName("EUC-KR")));

    mvc.perform(multipart("/api/import/xsd/file").file(file))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("ORDER"));
    verify(importer).importXsd(XSD);
  }

  @Test
  void 빈_파일은_400() throws Exception {
    MockMultipartFile empty = new MockMultipartFile("file", "empty.xsd", "application/xml", new byte[0]);
    mvc.perform(multipart("/api/import/xsd/file").file(empty)).andExpect(status().isBadRequest());
  }
}

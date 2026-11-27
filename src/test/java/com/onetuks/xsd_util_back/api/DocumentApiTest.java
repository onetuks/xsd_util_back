package com.onetuks.xsd_util_back.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DocumentApiTest extends ApiTestSupport {

  private long create() throws Exception {
    String body = mvc.perform(post("/api/documents").contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "MATNR", null)))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.name").value("ORDER_IF"))
        .andExpect(jsonPath("$.fieldCount").value(2))
        .andExpect(jsonPath("$.latestVersionNo").value(1))
        .andExpect(jsonPath("$.root.children[0].children[0].attrs[0].mode").value("fixed"))
        .andReturn().getResponse().getContentAsString();
    return ((Number) JsonPath.read(body, "$.id")).longValue();
  }

  private long lockVersion(long id) throws Exception {
    String body = mvc.perform(get("/api/documents/" + id)).andReturn().getResponse().getContentAsString();
    return ((Number) JsonPath.read(body, "$.lockVersion")).longValue();
  }

  @Test
  void 생성_조회_목록() throws Exception {
    long id = create();

    mvc.perform(get("/api/documents/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.root.children[0].name").value("HEADER"))
        .andExpect(jsonPath("$.root.children[0].desc").value("헤더"));

    mvc.perform(get("/api/documents"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].fieldCount").value(2));
  }

  @Test
  void 수정하면_새_버전이_생기고_내용이_같으면_버전이_늘지_않는다() throws Exception {
    long id = create();

    mvc.perform(put("/api/documents/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "QTY", lockVersion(id))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.latestVersionNo").value(2))
        .andExpect(jsonPath("$.root.children[0].children[0].name").value("QTY"));

    mvc.perform(put("/api/documents/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "QTY", lockVersion(id))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.latestVersionNo").value(2));

    mvc.perform(get("/api/documents/" + id + "/versions"))
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].versionNo").value(2));

    mvc.perform(get("/api/documents/" + id + "/versions/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.root.children[0].children[0].name").value("MATNR"));
  }

  @Test
  void 오래된_lockVersion으로_저장하면_409() throws Exception {
    long id = create();
    long stale = lockVersion(id);

    mvc.perform(put("/api/documents/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "QTY", stale)))
        .andExpect(status().isOk());

    mvc.perform(put("/api/documents/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "UNIT", stale)))
        .andExpect(status().isConflict());
  }

  @Test
  void 검증_실패는_400() throws Exception {
    mvc.perform(post("/api/documents").contentType(MediaType.APPLICATION_JSON)
            .content(doc("", "MATNR", null)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 삭제하면_404() throws Exception {
    long id = create();
    mvc.perform(delete("/api/documents/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/documents/" + id)).andExpect(status().isNotFound());
  }

  @Test
  void 두_버전을_비교한다() throws Exception {
    long id = create();
    mvc.perform(put("/api/documents/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(doc("ORDER_IF", "QTY", lockVersion(id))))
        .andExpect(status().isOk());

    mvc.perform(get("/api/documents/" + id + "/diff").param("from", "1").param("to", "2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.summary").value("이름 변경 1"))
        .andExpect(jsonPath("$.changes[0].type").value("RENAMED"))
        .andExpect(jsonPath("$.changes[0].path").value("HEADER/QTY"))
        .andExpect(jsonPath("$.changes[0].before").value("MATNR"));
  }
}

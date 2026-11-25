package com.onetuks.xsd_util_back.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SnippetAndPresetApiTest extends ApiTestSupport {

  private static final String SNIPPET = """
      { "title": "공통 리턴", "description": "RTN_CODE/RTN_MSG",
        "nodes": [
          { "id": "r", "name": "RESULT", "occ": "0..1", "desc": "", "attrs": [], "collapsed": false,
            "children": [
              { "id": "c", "name": "RTN_CODE", "occ": "0..1", "desc": "", "attrs": [], "children": [], "collapsed": false },
              { "id": "m", "name": "RTN_MSG", "occ": "0..1", "desc": "", "attrs": [], "children": [], "collapsed": false }
            ] }
        ] }
      """;

  @Test
  void 스니펫_CRUD() throws Exception {
    String body = mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON).content(SNIPPET))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.fieldCount").value(3))
        .andExpect(jsonPath("$.nodes[0].children", hasSize(2)))
        .andReturn().getResponse().getContentAsString();
    long id = ((Number) JsonPath.read(body, "$.id")).longValue();

    mvc.perform(get("/api/snippets")).andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].title").value("공통 리턴"));

    mvc.perform(put("/api/snippets/" + id).contentType(MediaType.APPLICATION_JSON)
            .content(SNIPPET.replace("공통 리턴", "공통 결과")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("공통 결과"));

    mvc.perform(delete("/api/snippets/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/snippets/" + id)).andExpect(status().isNotFound());
  }

  @Test
  void 빈_스니펫은_400() throws Exception {
    mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON)
            .content("{ \"title\": \"x\", \"nodes\": [] }"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 기본_프리셋이_들어있고_추가_수정_삭제된다() throws Exception {
    mvc.perform(get("/api/attr-presets"))
        .andExpect(jsonPath("$", hasSize(3)))
        .andExpect(jsonPath("$[0].name").value("isInput"))
        .andExpect(jsonPath("$[2].value").value("No"));

    String body = mvc.perform(post("/api/attr-presets").contentType(MediaType.APPLICATION_JSON)
            .content("{ \"name\": \"type\", \"value\": \"VARCHAR\", \"description\": \"DB 타입\" }"))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();
    long id = ((Number) JsonPath.read(body, "$.id")).longValue();

    mvc.perform(put("/api/attr-presets/" + id).contentType(MediaType.APPLICATION_JSON)
            .content("{ \"name\": \"type\", \"value\": \"NUMERIC\" }"))
        .andExpect(jsonPath("$.value").value("NUMERIC"));

    mvc.perform(post("/api/attr-presets").contentType(MediaType.APPLICATION_JSON)
            .content("{ \"name\": \"1bad\", \"value\": \"x\" }"))
        .andExpect(status().isBadRequest());

    mvc.perform(delete("/api/attr-presets/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/attr-presets")).andExpect(jsonPath("$", hasSize(3)));
  }
}

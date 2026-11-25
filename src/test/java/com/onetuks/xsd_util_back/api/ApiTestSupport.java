package com.onetuks.xsd_util_back.api;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** 전체 컨텍스트 + MockMvc. (DB 는 테스트용 인메모리 H2) */
abstract class ApiTestSupport {

  @Autowired
  private WebApplicationContext context;

  protected MockMvc mvc;

  @BeforeEach
  void setUpMockMvc() {
    mvc = MockMvcBuilders.webAppContextSetup(context).build();
  }

  protected static String doc(String name, String fieldName, Long lockVersion) {
    return """
        {
          "name": "%s",
          "namespace": "urn:example:order",
          "output": "MT",
          "lockVersion": %s,
          "root": {
            "id": "root", "name": "", "occ": "1..1", "desc": "", "attrs": [], "collapsed": false,
            "children": [
              { "id": "h", "name": "HEADER", "occ": "0..1", "desc": "헤더", "attrs": [], "collapsed": false,
                "children": [
                  { "id": "f", "name": "%s", "occ": "0..1", "desc": "", "collapsed": false, "children": [],
                    "attrs": [ { "name": "hasQuot", "value": "No", "mode": "fixed" } ] }
                ] }
            ]
          }
        }
        """.formatted(name, lockVersion == null ? "null" : lockVersion.toString(), fieldName);
  }
}

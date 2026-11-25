package com.onetuks.xsd_util_back.common;

import com.onetuks.xsd_util_back.model.FieldNode;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** 트리 구조를 DB 의 JSON 텍스트 컬럼과 주고받는 변환기. */
@Component
public class JsonCodec {

  private static final TypeReference<List<FieldNode>> NODE_LIST = new TypeReference<>() {};

  private final JsonMapper jsonMapper;

  public JsonCodec(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public String write(Object value) {
    return jsonMapper.writeValueAsString(value);
  }

  public FieldNode readNode(String json) {
    return jsonMapper.readValue(json, FieldNode.class);
  }

  public List<FieldNode> readNodes(String json) {
    return jsonMapper.readValue(json, NODE_LIST);
  }
}

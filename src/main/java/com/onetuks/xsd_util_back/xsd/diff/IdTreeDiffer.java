package com.onetuks.xsd_util_back.xsd.diff;

import com.onetuks.xsd_util_back.model.FieldNode;
import org.springframework.stereotype.Component;

/** [연습 과제 2] 여기를 구현하세요. 규칙은 {@link TreeDiffer} 주석에 있습니다. */
@Component
public class IdTreeDiffer implements TreeDiffer {

  @Override
  public DiffResult diff(FieldNode before, FieldNode after) {
    throw new UnsupportedOperationException("버전 비교는 아직 구현되지 않았습니다 (연습 과제 2)");
  }
}

package com.onetuks.xsd_util_back.preset;

import com.onetuks.xsd_util_back.common.NotFoundException;
import com.onetuks.xsd_util_back.preset.AttrPresetDtos.Response;
import com.onetuks.xsd_util_back.preset.AttrPresetDtos.SaveRequest;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AttrPresetService implements ApplicationRunner {

  private final AttrPresetRepository presets;

  public AttrPresetService(AttrPresetRepository presets) {
    this.presets = presets;
  }

  /** 처음 기동할 때 기본 JDBC 프리셋을 넣어 둡니다. */
  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (presets.count() > 0) {
      return;
    }
    presets.saveAll(List.of(
        new AttrPresetEntity("isInput", "true", "프로시저 입력 파라미터", 10),
        new AttrPresetEntity("isOutput", "true", "프로시저 출력 파라미터", 20),
        new AttrPresetEntity("hasQuot", "No", "값을 따옴표 없이 전달", 30)));
  }

  public List<Response> list() {
    return presets.findAllByOrderBySortOrderAscIdAsc().stream().map(Response::of).toList();
  }

  @Transactional
  public Response create(SaveRequest req) {
    int order = req.sortOrder() != null ? req.sortOrder() : (int) (presets.count() + 1) * 10;
    return Response.of(presets.save(
        new AttrPresetEntity(req.name().trim(), req.value(), req.description(), order)));
  }

  @Transactional
  public Response update(Long id, SaveRequest req) {
    AttrPresetEntity p = find(id);
    p.update(req.name().trim(), req.value(), req.description(),
        req.sortOrder() != null ? req.sortOrder() : p.getSortOrder());
    return Response.of(p);
  }

  @Transactional
  public void delete(Long id) {
    presets.delete(find(id));
  }

  private AttrPresetEntity find(Long id) {
    return presets.findById(id).orElseThrow(() -> new NotFoundException("프리셋을 찾을 수 없습니다: " + id));
  }
}

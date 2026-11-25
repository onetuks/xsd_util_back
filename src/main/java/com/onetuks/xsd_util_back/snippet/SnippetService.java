package com.onetuks.xsd_util_back.snippet;

import com.onetuks.xsd_util_back.common.JsonCodec;
import com.onetuks.xsd_util_back.common.NotFoundException;
import com.onetuks.xsd_util_back.model.FieldNode;
import com.onetuks.xsd_util_back.snippet.SnippetDtos.Detail;
import com.onetuks.xsd_util_back.snippet.SnippetDtos.SaveRequest;
import com.onetuks.xsd_util_back.snippet.SnippetDtos.Summary;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SnippetService {

  private final SnippetRepository snippets;
  private final JsonCodec json;

  public SnippetService(SnippetRepository snippets, JsonCodec json) {
    this.snippets = snippets;
    this.json = json;
  }

  public List<Summary> list() {
    return snippets.findAllByOrderByTitleAsc().stream()
        .map(s -> new Summary(s.getId(), s.getTitle(), s.getDescription(), s.getFieldCount(), s.getUpdatedAt()))
        .toList();
  }

  public Detail get(Long id) {
    return toDetail(find(id));
  }

  @Transactional
  public Detail create(SaveRequest req) {
    SnippetEntity saved = snippets.save(
        new SnippetEntity(req.title().trim(), req.description(), json.write(req.nodes()), count(req.nodes())));
    snippets.flush();
    return toDetail(saved);
  }

  @Transactional
  public Detail update(Long id, SaveRequest req) {
    SnippetEntity s = find(id);
    s.update(req.title().trim(), req.description(), json.write(req.nodes()), count(req.nodes()));
    snippets.flush();
    return toDetail(s);
  }

  @Transactional
  public void delete(Long id) {
    snippets.delete(find(id));
  }

  private SnippetEntity find(Long id) {
    return snippets.findById(id).orElseThrow(() -> new NotFoundException("스니펫을 찾을 수 없습니다: " + id));
  }

  private Detail toDetail(SnippetEntity s) {
    return new Detail(s.getId(), s.getTitle(), s.getDescription(), json.readNodes(s.getNodesJson()),
        s.getFieldCount(), s.getUpdatedAt());
  }

  private static int count(List<FieldNode> nodes) {
    return nodes.stream().mapToInt(n -> 1 + n.countDescendants()).sum();
  }
}

package com.onetuks.xsd_util_back.document;

import com.onetuks.xsd_util_back.common.ConflictException;
import com.onetuks.xsd_util_back.common.JsonCodec;
import com.onetuks.xsd_util_back.common.NotFoundException;
import com.onetuks.xsd_util_back.document.DocumentDtos.Detail;
import com.onetuks.xsd_util_back.document.DocumentDtos.SaveRequest;
import com.onetuks.xsd_util_back.document.DocumentDtos.Summary;
import com.onetuks.xsd_util_back.document.DocumentDtos.VersionDetail;
import com.onetuks.xsd_util_back.document.DocumentDtos.VersionSummary;
import com.onetuks.xsd_util_back.model.DocumentContent;
import com.onetuks.xsd_util_back.model.FieldNode;
import com.onetuks.xsd_util_back.xsd.diff.DiffResult;
import com.onetuks.xsd_util_back.xsd.diff.TreeDiffer;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DocumentService {

  private final XsdDocumentRepository documents;
  private final DocumentVersionRepository versions;
  private final JsonCodec json;
  private final TreeDiffer differ;

  public DocumentService(XsdDocumentRepository documents, DocumentVersionRepository versions,
      JsonCodec json, TreeDiffer differ) {
    this.documents = documents;
    this.versions = versions;
    this.json = json;
    this.differ = differ;
  }

  public List<Summary> list() {
    return documents.findAllByOrderByUpdatedAtDesc().stream().map(Summary::of).toList();
  }

  public Detail get(Long id) {
    return toDetail(find(id));
  }

  @Transactional
  public Detail create(SaveRequest req) {
    String rootJson = json.write(req.root());
    XsdDocumentEntity doc = documents.save(new XsdDocumentEntity(
        req.name().trim(), req.namespaceOrEmpty(), req.output(), rootJson, req.root().countDescendants()));
    versions.save(new DocumentVersionEntity(doc, doc.nextVersionNo(), messageOr(req, "최초 저장")));
    documents.flush();
    return toDetail(doc);
  }

  /** 내용이 바뀐 경우에만 새 버전을 남깁니다. */
  @Transactional
  public Detail update(Long id, SaveRequest req) {
    XsdDocumentEntity doc = find(id);
    if (req.lockVersion() == null || !Objects.equals(doc.getLockVersion(), req.lockVersion())) {
      throw new ConflictException("다른 곳에서 먼저 저장된 문서입니다. 다시 불러온 뒤 저장해 주세요.");
    }
    String name = req.name().trim();
    String rootJson = json.write(req.root());
    if (doc.sameContent(name, req.namespaceOrEmpty(), req.output(), rootJson)) {
      return toDetail(doc);
    }
    doc.update(name, req.namespaceOrEmpty(), req.output(), rootJson, req.root().countDescendants());
    versions.save(new DocumentVersionEntity(doc, doc.nextVersionNo(), messageOr(req, null)));
    documents.flush();
    return toDetail(doc);
  }

  @Transactional
  public void delete(Long id) {
    XsdDocumentEntity doc = find(id);
    versions.deleteAllByDocumentId(doc.getId());
    documents.delete(doc);
  }

  public List<VersionSummary> versions(Long id) {
    find(id);
    return versions.findAllByDocumentIdOrderByVersionNoDesc(id).stream().map(VersionSummary::of).toList();
  }

  public VersionDetail version(Long id, int versionNo) {
    DocumentVersionEntity v = findVersion(id, versionNo);
    return new VersionDetail(v.getVersionNo(), v.getMessage(), v.getCreatedAt(), contentOf(v));
  }

  /** 두 버전 비교. 실제 비교는 연습 과제인 {@link TreeDiffer} 가 합니다. */
  public DiffResult diff(Long id, int fromVersion, int toVersion) {
    FieldNode before = json.readNode(findVersion(id, fromVersion).getRootJson());
    FieldNode after = json.readNode(findVersion(id, toVersion).getRootJson());
    return differ.diff(before, after);
  }

  private XsdDocumentEntity find(Long id) {
    return documents.findById(id).orElseThrow(() -> new NotFoundException("문서를 찾을 수 없습니다: " + id));
  }

  private DocumentVersionEntity findVersion(Long id, int versionNo) {
    return versions.findByDocumentIdAndVersionNo(id, versionNo)
        .orElseThrow(() -> new NotFoundException("버전을 찾을 수 없습니다: " + id + " v" + versionNo));
  }

  private DocumentContent contentOf(DocumentVersionEntity v) {
    return new DocumentContent(v.getName(), v.getNamespace(), v.getOutput(), json.readNode(v.getRootJson()));
  }

  private Detail toDetail(XsdDocumentEntity e) {
    return new Detail(e.getId(), e.getName(), e.getNamespace(), e.getOutput(), json.readNode(e.getRootJson()),
        e.getFieldCount(), e.getLatestVersionNo(), e.getLockVersion(), e.getCreatedAt(), e.getUpdatedAt());
  }

  private static String messageOr(SaveRequest req, String fallback) {
    return req.message() == null || req.message().isBlank() ? fallback : req.message().trim();
  }
}

package com.onetuks.xsd_util_back.document;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentVersionRepository extends JpaRepository<DocumentVersionEntity, Long> {

  List<DocumentVersionEntity> findAllByDocumentIdOrderByVersionNoDesc(Long documentId);

  Optional<DocumentVersionEntity> findByDocumentIdAndVersionNo(Long documentId, int versionNo);

  void deleteAllByDocumentId(Long documentId);
}

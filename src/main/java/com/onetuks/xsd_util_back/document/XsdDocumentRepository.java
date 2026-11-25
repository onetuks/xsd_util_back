package com.onetuks.xsd_util_back.document;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface XsdDocumentRepository extends JpaRepository<XsdDocumentEntity, Long> {

  List<XsdDocumentEntity> findAllByOrderByUpdatedAtDesc();
}

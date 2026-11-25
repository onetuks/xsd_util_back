package com.onetuks.xsd_util_back.snippet;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SnippetRepository extends JpaRepository<SnippetEntity, Long> {

  List<SnippetEntity> findAllByOrderByTitleAsc();
}

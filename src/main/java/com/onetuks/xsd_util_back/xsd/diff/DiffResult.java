package com.onetuks.xsd_util_back.xsd.diff;

import java.util.List;
import java.util.Map;

/**
 * @param changes 변경 목록 (after 트리의 문서 순서, REMOVED 는 맨 뒤에 before 문서 순서로)
 * @param counts  종류별 건수 (0건인 종류는 넣지 않음)
 * @param summary 사람이 읽는 요약. 예: "추가 2 · 삭제 1 · 이동 1". 변경이 없으면 "변경 없음"
 */
public record DiffResult(List<Change> changes, Map<ChangeType, Integer> counts, String summary) {}

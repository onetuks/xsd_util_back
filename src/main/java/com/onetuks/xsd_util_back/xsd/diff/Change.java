package com.onetuks.xsd_util_back.xsd.diff;

/**
 * 변경 한 건.
 *
 * @param type   변경 종류
 * @param nodeId 대상 노드 id
 * @param path   after 기준 경로 (REMOVED 는 before 기준). 루트 아래부터 이름을 "/" 로 연결. 예: "ITEM/MATNR"
 * @param before 변경 전 값 (RENAMED: 이전 이름, MOVED: 이전 경로, *_CHANGED: 이전 값). 없으면 null
 * @param after  변경 후 값. 없으면 null
 */
public record Change(ChangeType type, String nodeId, String path, String before, String after) {}

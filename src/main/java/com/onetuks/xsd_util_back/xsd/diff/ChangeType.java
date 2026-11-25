package com.onetuks.xsd_util_back.xsd.diff;

public enum ChangeType {
  /** after 에만 있는 노드 */
  ADDED,
  /** before 에만 있는 노드 */
  REMOVED,
  /** 부모가 바뀌었거나, 같은 부모 안에서 형제 순서가 바뀐 노드 */
  MOVED,
  /** 이름 변경 */
  RENAMED,
  /** Occurrence 변경 */
  OCCURRENCE_CHANGED,
  /** description 변경 */
  DESCRIPTION_CHANGED,
  /** 속성(attrs) 추가·삭제·값 변경 */
  ATTRIBUTES_CHANGED
}

package com.onetuks.xsd_util_back.xsd.diff;

import com.onetuks.xsd_util_back.model.FieldNode;

/**
 * [연습 과제 2] 두 버전의 루트 트리를 비교합니다.
 *
 * <p>규칙
 * <ul>
 *   <li>노드는 id 로 매칭합니다. 루트(id="root") 자체는 비교 대상이 아닙니다(desc 변경만 DESCRIPTION_CHANGED 로 보고).</li>
 *   <li>한 노드에 여러 변경이 있으면 각각 한 건씩 보고합니다 (예: MOVED + RENAMED).</li>
 *   <li>노드가 추가/삭제되면 그 하위 노드도 각각 ADDED/REMOVED 로 보고합니다.</li>
 *   <li>MOVED: 부모가 바뀐 경우 항상. 부모가 같으면, 양쪽 모두에 있는 형제들만 놓고 본 상대 순서가
 *       바뀐 노드만 (추가/삭제 때문에 index 가 밀린 것은 이동이 아님). 서로 자리를 바꾼 두 노드는
 *       둘 다 MOVED 로 보고해도 되고 하나만 보고해도 됩니다 (테스트는 최소 1건만 확인).</li>
 *   <li>속성은 name 기준으로 비교하고, value 나 mode 가 달라도 ATTRIBUTES_CHANGED.
 *       before/after 에는 "hasQuot=No(fixed), isInput=true(default)" 처럼 name 순으로 정렬한 문자열.</li>
 *   <li>요약 순서: 추가, 삭제, 이동, 이름 변경, Occurrence 변경, 설명 변경, 속성 변경.</li>
 * </ul>
 *
 * <p>테스트: src/test/java/.../xsd/diff/TreeDifferSpecTest.java ({@code ./gradlew practiceTest})
 */
public interface TreeDiffer {

  DiffResult diff(FieldNode before, FieldNode after);
}

package com.onetuks.xsd_util_back.xsd.importer;

import com.onetuks.xsd_util_back.model.DocumentContent;

/**
 * [연습 과제 1] XSD 텍스트를 편집기 트리({@link DocumentContent})로 바꿉니다.
 *
 * <p>규칙 (프론트엔드 src/core/xsd.ts 생성 규칙의 역방향)
 * <ul>
 *   <li>최상위 {@code xsd:element} 가 있으면 output=MT, 없으면 DT.</li>
 *   <li>문서 이름 = 최상위 complexType 이름에서 {@code DT_} 접두어를 뗀 값
 *       (MT 이면 element 이름에서 {@code MT_} 를 떼도 같은 값이어야 함).</li>
 *   <li>namespace = schema 의 targetNamespace (없으면 "").</li>
 *   <li>루트 노드: id="root", name="", occ="1..1", desc=루트 complexType 의 documentation.</li>
 *   <li>minOccurs/maxOccurs → occ: 기본값은 둘 다 1.
 *       (0,1)→"0..1", (1,1)→"1..1", (0,unbounded)→"0..unbounded", (1,unbounded)→"1..unbounded".
 *       maxOccurs 가 2 이상 숫자면 unbounded 로 취급.</li>
 *   <li>{@code xsd:annotation/xsd:documentation} → desc. (appinfo 는 무시)</li>
 *   <li>simpleContent/extension 안의 attribute, sequence 뒤의 attribute → attrs.
 *       fixed 가 있으면 mode=fixed, default 가 있으면 mode=default, 둘 다 없으면 mode=declare(value="").</li>
 *   <li>{@code type="DT_X"} 나 {@code type="p1:DT_X"} 처럼 같은 스키마의 named complexType 을 참조하면
 *       그 구조를 인라인으로 펼칩니다. {@code xsd:*} 내장 타입은 리프 필드입니다.</li>
 *   <li>노드 id 는 새로 만듭니다(중복만 없으면 형식 자유). collapsed=false.</li>
 *   <li>XML 이 아니거나 xsd:schema 가 아니거나 complexType 이 없으면 {@link XsdImportException}.</li>
 * </ul>
 *
 * <p>테스트: src/test/java/.../xsd/importer/XsdImporterSpecTest.java ({@code ./gradlew practiceTest})
 *
 * <meta>
 * <xsd:schema>
 *   <xsd:complexType>
 *     <xsd:element>
 *       ...
 *     </xsd:element>
 *   </xsd:complexType>
 * </xsd:schema>
 */
public interface XsdImporter {

  DocumentContent importXsd(String xsd);
}

package com.onetuks.xsd_util_back.xsd.importer;

/** 가져올 수 없는 XSD (400 Bad Request 로 응답). */
public class XsdImportException extends RuntimeException {

  public XsdImportException(String message) {
    super(message);
  }

  public XsdImportException(String message, Throwable cause) {
    super(message, cause);
  }
}

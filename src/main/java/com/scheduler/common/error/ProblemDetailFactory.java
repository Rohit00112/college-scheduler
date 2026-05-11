package com.scheduler.common.error;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class ProblemDetailFactory {
  private ProblemDetailFactory() {}

  public static ProblemDetail of(HttpStatus status, String code, String title) {
    return of(status, code, title, null);
  }

  public static ProblemDetail of(
      HttpStatus status, String code, String title, List<ApiError> errors) {
    var pd = ProblemDetail.forStatus(status);
    pd.setType(URI.create("about:blank"));
    pd.setTitle(title);
    pd.setProperty("code", code);
    pd.setProperty("traceId", UUID.randomUUID().toString());
    if (errors != null && !errors.isEmpty()) pd.setProperty("errors", errors);
    return pd;
  }
}

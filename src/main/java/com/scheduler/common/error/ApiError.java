package com.scheduler.common.error;

import java.util.List;

public record ApiError(String field, String msg) {
  public static List<ApiError> of(String field, String msg) {
    return List.of(new ApiError(field, msg));
  }
}

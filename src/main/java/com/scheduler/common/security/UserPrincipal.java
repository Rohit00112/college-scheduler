package com.scheduler.common.security;

import java.util.List;

public record UserPrincipal(Long id, String email, List<String> roles) {}

package com.codivora.education.library.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReserveRequest(@NotBlank String memberId, @NotBlank String isbn) {}

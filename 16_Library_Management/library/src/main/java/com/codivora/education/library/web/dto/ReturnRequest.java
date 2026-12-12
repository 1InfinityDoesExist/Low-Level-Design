package com.codivora.education.library.web.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ReturnRequest(@NotBlank String loanId, LocalDate returnedOn) {}

package com.codivora.education.library.web.dto;

import java.time.LocalDate;

public record RenewResponse(String loanId, LocalDate newDueOn) {}

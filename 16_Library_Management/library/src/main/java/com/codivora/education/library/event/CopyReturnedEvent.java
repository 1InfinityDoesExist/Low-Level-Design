package com.codivora.education.library.event;

import com.codivora.education.library.domain.Money;
import java.util.Optional;

public record CopyReturnedEvent(
    String bookTitle,
    String barcode,
    String returningMemberId,
    Money fine,
    Optional<String> notifiedMemberId) {}

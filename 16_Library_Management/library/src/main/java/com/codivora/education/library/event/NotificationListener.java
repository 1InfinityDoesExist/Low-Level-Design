package com.codivora.education.library.event;

import org.springframework.stereotype.Component;

@Component
public final class NotificationListener implements ReturnListener {
  @Override
  public void onCopyReturned(CopyReturnedEvent event) {
    event
        .notifiedMemberId()
        .ifPresent(
            memberId ->
                System.out.println(
                    "    [notify] "
                        + memberId
                        + ": a copy of '"
                        + event.bookTitle()
                        + "' is held for you (barcode "
                        + event.barcode()
                        + ")"));
  }
}

package com.codivora.education.library.event;

import org.springframework.stereotype.Component;

@Component
public final class AuditListener implements ReturnListener {
  @Override
  public void onCopyReturned(CopyReturnedEvent event) {
    System.out.println(
        "    [audit] copy "
            + event.barcode()
            + " returned by "
            + event.returningMemberId()
            + ", fine "
            + event.fine());
  }
}

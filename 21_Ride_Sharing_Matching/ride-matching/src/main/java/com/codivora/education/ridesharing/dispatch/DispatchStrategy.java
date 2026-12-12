package com.codivora.education.ridesharing.dispatch;

import com.codivora.education.ridesharing.domain.Driver;
import java.util.List;

public interface DispatchStrategy {
  DispatchResult offer(List<Driver> ranked);

  String name();
}

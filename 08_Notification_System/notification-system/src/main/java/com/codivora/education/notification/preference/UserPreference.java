package com.codivora.education.notification.preference;

import com.codivora.education.notification.domain.ChannelType;
import java.util.Set;

public record UserPreference(String userId, Set<ChannelType> enabledChannels) {
  public UserPreference {
    enabledChannels = Set.copyOf(enabledChannels);
  }

  public boolean isEnabled(ChannelType channel) {
    return enabledChannels.contains(channel);
  }
}

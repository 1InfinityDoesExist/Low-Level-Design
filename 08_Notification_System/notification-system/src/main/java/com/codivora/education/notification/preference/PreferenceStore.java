package com.codivora.education.notification.preference;

import com.codivora.education.notification.domain.ChannelType;
import java.util.EnumSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PreferenceStore {
  private final Map<String, UserPreference> preferences = new ConcurrentHashMap<>();

  public void save(UserPreference preference) {
    preferences.put(preference.userId(), preference);
  }

  public UserPreference get(String userId) {
    return preferences.getOrDefault(
        userId, new UserPreference(userId, EnumSet.allOf(ChannelType.class)));
  }
}

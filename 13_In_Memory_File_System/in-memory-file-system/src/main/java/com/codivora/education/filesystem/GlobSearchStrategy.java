package com.codivora.education.filesystem;

import java.util.regex.Pattern;

public final class GlobSearchStrategy implements SearchStrategy {
  private final Pattern pattern;

  public GlobSearchStrategy(String glob) {
    this.pattern = Pattern.compile(globToRegex(glob));
  }

  @Override
  public boolean matches(String name) {
    return pattern.matcher(name).matches();
  }

  private static String globToRegex(String glob) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < glob.length(); i++) {
      char c = glob.charAt(i);
      if (c == '*') {
        sb.append(".*");
      } else if (c == '?') {
        sb.append('.');
      } else if ("\\.[]{}()+-^$|".indexOf(c) >= 0) {
        sb.append('\\').append(c);
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }
}

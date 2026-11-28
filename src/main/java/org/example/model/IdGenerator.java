package org.example.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {
  private static final Map<String, AtomicLong> COUNTERS = new ConcurrentHashMap<>();

  private IdGenerator() {
  }

  public static String next(String prefix) {
    long number = COUNTERS.computeIfAbsent(prefix, key -> new AtomicLong()).incrementAndGet();
    return prefix + "-" + number;
  }
}

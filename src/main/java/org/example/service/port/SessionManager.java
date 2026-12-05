package org.example.service.port;

import org.example.model.entity.User;

public interface SessionManager extends SessionReader {
  void start(User user);

  void end();
}

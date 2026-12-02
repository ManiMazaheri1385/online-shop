package org.example.service.port;

import org.example.model.value.HashedPassword;

public interface PasswordEncoder {
  HashedPassword hash(String plainPassword);

  boolean matches(String plainPassword, HashedPassword stored);
}

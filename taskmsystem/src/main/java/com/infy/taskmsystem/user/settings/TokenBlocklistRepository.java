package com.infy.taskmsystem.user.settings;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenBlocklistRepository extends JpaRepository<TokenBlocklist, String> {
}


package com.twg.springbootpractise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.twg.springbootpractise.entity.RefreshToken;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}

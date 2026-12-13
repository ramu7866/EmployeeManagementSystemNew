
package com.twg.springbootpractise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.twg.springbootpractise.entity.AccessTokenBlacklist;

public interface AccessTokenBlacklistRepository
        extends JpaRepository<AccessTokenBlacklist, Long> {

    Optional<AccessTokenBlacklist> findByTokenId(String tokenId);
}

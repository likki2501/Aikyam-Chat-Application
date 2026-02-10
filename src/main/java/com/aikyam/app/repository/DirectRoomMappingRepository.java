package com.aikyam.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.DirectRoomMapping;

@Repository
public interface DirectRoomMappingRepository
extends JpaRepository<DirectRoomMapping, Long> {

Optional<DirectRoomMapping> findByUser1AndUser2(
    AppUser user1,
    AppUser user2
);
}
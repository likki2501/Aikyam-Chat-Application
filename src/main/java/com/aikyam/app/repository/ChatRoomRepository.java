package com.aikyam.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.aikyam.app.entities.AppUser;
import com.aikyam.app.entities.ChatRoom;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
	@Query("""
	        SELECT r FROM DirectRoomMapping r
	        WHERE
	         (
	            (r.user1 = :userA AND r.user2 = :userB)
	            OR
	            (r.user1 = :userB AND r.user2 = :userA)
	        )
	    """)
	    Optional<ChatRoom> findDirectRoom(
	            @Param("userA") AppUser userA,
	            @Param("userB") AppUser userB
	    );

	Optional<ChatRoom> findByGroupHash(String groupHash);

	Optional<ChatRoom> findByMatrixRoomId(String roomId);
	
	@Query("""
		    SELECT r FROM ChatRoom r
		    JOIN r.participants p
		    WHERE p.user.id = :userId
		    AND r.roomType = com.aikyam.app.enums.RoomType.PRIVATE_GROUP
		""")
		List<ChatRoom> findAllPrivateGroupByUserId(Long userId);
	@Query("""
		    SELECT r FROM ChatRoom r
		    JOIN r.participants p
		    WHERE p.user.id = :userId
		    AND r.roomType = com.aikyam.app.enums.RoomType.DIRECT
		""")
	List<ChatRoom> findAllDirectRoomsByUserId(Long userId);

}

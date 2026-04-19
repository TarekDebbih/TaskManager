package com.tdeb.taskmanager.team;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TeamRepository extends JpaRepository<Team, UUID> {

    @Query("select distinct t from Team t join t.memberships m where m.user.id = :userId")
    List<Team> findAllByMember(UUID userId);
}

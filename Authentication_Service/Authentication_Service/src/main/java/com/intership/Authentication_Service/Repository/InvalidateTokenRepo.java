package com.intership.Authentication_Service.Repository;

import com.intership.Authentication_Service.Model.TokenLogOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface InvalidateTokenRepo extends JpaRepository<TokenLogOut, UUID> {
    boolean existsTokenLogOutByTokenId(UUID id);
    void deleteTokenLogOutByCreateAtAfter(LocalDateTime dateTime);
}

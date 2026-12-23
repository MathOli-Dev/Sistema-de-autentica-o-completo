package com.exemplo.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByHashAndType(String hash, Token.Type type);

    // retorna 1 só para quem conseguir apagar: garante uso único
    @Modifying
    @Query("delete from Token t where t.id = :id")
    int consume(@Param("id") Long id);

    @Modifying
    @Query("delete from Token t where t.user = :user")
    void deleteAllOf(@Param("user") User user);
}

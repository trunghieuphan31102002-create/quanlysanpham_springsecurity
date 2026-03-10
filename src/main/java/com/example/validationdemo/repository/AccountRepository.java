package com.example.validationdemo.repository;

import com.example.validationdemo.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    @Query("SELECT a FROM Account a WHERE a.loginName = :login_name")
    Optional<Account> findByLoginName(@Param("login_name") String loginName);
}

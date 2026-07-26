package com.gentx.gentxstore.repository;

import com.gentx.gentxstore.model.UserDtls;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserDtls,Integer> {

    public UserDtls findByEmail(String email);

        public List<UserDtls> findByRole(String role);

}

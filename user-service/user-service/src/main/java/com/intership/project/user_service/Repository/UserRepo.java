package com.intership.project.user_service.Repository;

import com.intership.project.user_service.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {

    public User findUserByEmail(@Param("email") String email);
    @Query(value = "SELECT u FROM User u WHERE u.status = true AND u.id= :id")
    public User findUserById(@Param("id")Long id);
    @Query(value = "SELECT case when count(u) > 0 then true else false end FROM User u WHERE u.email =:email AND u.status = true")
    boolean existsUserByEmail(@Param("email") String email);
    @Query(value = "SELECT case when count(u) > 0 then true else false end FROM User u WHERE u.name =:name AND u.status = true")
    boolean existsUserByName(@Param("name") String name);
    @Query(value = "SELECT case when count(u) > 0 then true else false end FROM User u WHERE u.id=:id AND u.status = true")
    boolean existsUserById(@Param("id") Long id);


    @Query("SELECT u FROM User  u WHERE  u.status = true ")
    public List<User> findAll();

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.status = false WHERE u.id =:id")
    public int blockUser(@Param("id") Long id);

}

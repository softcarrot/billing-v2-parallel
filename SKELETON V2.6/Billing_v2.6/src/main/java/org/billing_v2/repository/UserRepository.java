package org.billing_v2.repository;

import jakarta.transaction.Transactional;
import org.billing_v2.entities.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User,Integer> {
    @Query("SELECT u FROM User u WHERE u.role = 'PRO'")
    public List<User> findAllSupplier();
    @Query("SELECT u FROM User u WHERE u.userId = ?1")
    public User findByUserId(int user_id);
    @Query("SELECT u FROM User u WHERE u.name = ?1 AND u.password =?2")
    public Optional<User> checkUserToLogin(String name,String password);

    @Query("UPDATE User u SET u.state = true WHERE u.userId = ?1")
    @Modifying
    @Transactional
    public void activate(int userId);
    @Query("UPDATE User u SET u.state = false WHERE u.userId = ?1")
    @Modifying
    @Transactional
    public void deactivate(int userId);
}

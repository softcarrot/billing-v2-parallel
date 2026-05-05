package org.billing_v2.repository;

import org.billing_v2.entities.Client;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends CrudRepository<Client, Integer> {
    @Query("SELECT c FROM Client c WHERE c.userByUserId.userId = ?1")
    public List<Client> findAllByUserId(int user_id);
    @Query("SELECT c FROM Client c WHERE c.clientId = ?1")
    public Client findByClientId(int client_id);
    @Query("SELECT c FROM Client c WHERE c.userByUserId.userId = ?1 AND c.name LIKE %?2%")
    public List<Client> findAllByUserIdAndName (int userId, String name);

    @Query("SELECT c FROM Client c WHERE c.userByUserId.userId = ?1 AND c.id LIKE %?2%")
    public List<Client> findAllByUserIdAndCedula (int userId, String cedula);

}

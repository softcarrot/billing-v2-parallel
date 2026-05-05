package org.billing_v2.repository;


import org.billing_v2.entities.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends CrudRepository<Product, Integer> {
    @Query("SELECT p FROM Product p WHERE p.userByUserId.userId = ?1")
    public List<Product> findAllByUserId(int user_id);
    @Query("SELECT p FROM Product p WHERE p.productId = ?1")
    public Product findByProductId(int product_id);
    @Query("SELECT p FROM Product p WHERE p.userByUserId.userId = ?1 AND p.name LIKE %?2%")
    public List<Product> searchAllByUserIdAndName(int userId, String name);

}

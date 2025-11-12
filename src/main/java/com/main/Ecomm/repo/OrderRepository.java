package com.main.Ecomm.repo;

import com.main.Ecomm.model.Order;
import com.main.Ecomm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order,Long> {

   @Query("SELECT o from Order o JOIN FETCH o.user")
    List<Order> findAllOrdersWithUsers();

    List<Order> findByUser(User user);

}

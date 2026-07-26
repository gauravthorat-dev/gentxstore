package com.gentx.gentxstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gentx.gentxstore.model.ProductOrder;

public interface ProductOrderRepository extends JpaRepository<ProductOrder,Integer>{

    List<ProductOrder> findByUserId(Integer userId);



    

    
}

package com.gentx.gentxstore.service;

import java.util.List;

import com.gentx.gentxstore.model.OrderRequest;
import com.gentx.gentxstore.model.ProductOrder;

public interface OrderService {

    public void saveOrder(Integer userId,OrderRequest orderRequest);

    public List<ProductOrder> getOrdersByUser(Integer userId);

    public Boolean updateOrderStatus(Integer id, String status);

    public List<ProductOrder> getAllOrders();

    
}

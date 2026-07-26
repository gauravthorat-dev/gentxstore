package com.gentx.gentxstore.service.impl;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gentx.gentxstore.model.Cart;
import com.gentx.gentxstore.model.OrderAddress;
import com.gentx.gentxstore.model.OrderRequest;
import com.gentx.gentxstore.model.ProductOrder;
import com.gentx.gentxstore.repository.CartRepository;
import com.gentx.gentxstore.repository.ProductOrderRepository;
import com.gentx.gentxstore.service.OrderService;
import com.gentx.gentxstore.util.OrderStatus;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private final CartRepository cartRepository;

    @Autowired
    private ProductOrderRepository orderRepository;

    OrderServiceImpl(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Override
    public void saveOrder(Integer userId,OrderRequest orderRequest) {

        List<Cart> carts = cartRepository.findByUserId(userId);

        for(Cart cart:carts){

            ProductOrder order = new ProductOrder();

            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());

            // order.setOrderDate(new Timestamp(System.currentTimeMillis()));

            
            order.setProduct(cart.getProduct());
            order.setPrice(cart.getProduct().getDiscountPrice());
            
            order.setQuantity(cart.getQuantity());
            order.setUser(cart.getUser());

            order.setStatus(OrderStatus.IN_PROGRESS.getName());
            order.setPaymentType(orderRequest.getPaymentType());

            OrderAddress address = new OrderAddress();
            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());

            order.setOrderAddress(address);

            orderRepository.save(order);

        }
    }

    @Override
    public List<ProductOrder> getOrdersByUser(Integer userId) {

        List<ProductOrder> orders = orderRepository.findByUserId(userId);
        return orders;
    }

    @Override
    public Boolean updateOrderStatus(Integer id, String status) {

        Optional<ProductOrder> findById = orderRepository.findById(id);
        if (findById.isPresent()) {

            ProductOrder productOrder = findById.get();
            productOrder.setStatus(status);
            orderRepository.save(productOrder);
            return true;
            
        }
        return false;
    }

    @Override
    public List<ProductOrder> getAllOrders() {

        return orderRepository.findAll();
    }


    

    

    

    
    
}

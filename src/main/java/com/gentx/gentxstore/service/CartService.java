package com.gentx.gentxstore.service;


import java.util.List;

import com.gentx.gentxstore.model.Cart;

public interface CartService {

    public Cart saveCart(Integer productId , Integer userId);

    public List<Cart> getCartsByUser(Integer userId);

    public Integer getCountCart(Integer userId);

    public void updateQuantity(String sy, Integer cid);
    
    
}

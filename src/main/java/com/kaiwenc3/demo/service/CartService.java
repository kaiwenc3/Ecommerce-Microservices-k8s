package com.kaiwenc3.demo.service;

import com.kaiwenc3.demo.dto.CartItemRequest;
import com.kaiwenc3.demo.entity.CartItem;
import com.kaiwenc3.demo.entity.Product;
import com.kaiwenc3.demo.entity.User;
import com.kaiwenc3.demo.repository.CartItemRepository;
import com.kaiwenc3.demo.repository.ProductRepository;
import com.kaiwenc3.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private UserRepository userRepository;


    public boolean addToCart(String userId, CartItemRequest cartItemRequest) {
        // look for product
        Optional<Product> productOpt = productRepository.findById(cartItemRequest.getProductId());

        // if product not found, return false
        if (!productOpt.isPresent()) {
            return false;
        }

        Product product = productOpt.get();

        // check stock quantity, if not enough, return false
        if (product.getStockQuantity() < cartItemRequest.getQuantity()) {
            return false;
        }
        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));

        // if user not found, return false
        if (!userOpt.isPresent()) {
            return false;
        }

        User user = userOpt.get();

        CartItem existingCartItem = cartItemRepository.findByUserAndProduct(user, product);
        if (existingCartItem != null) {
            // update the quantity for this cart item
            existingCartItem.setQuantity(existingCartItem.getQuantity() + cartItemRequest.getQuantity());
            existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
            cartItemRepository.save(existingCartItem);
        } else {
            // create a new cart item to represent this product in the user's cart
            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(cartItemRequest.getQuantity());
            cartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(cartItemRequest.getQuantity())));
            cartItemRepository.save(cartItem);
        }
        return true;
    }

    public boolean removeItemFromCart(String userId, Long productId) {
        Optional<Product> productOpt = productRepository.findById(productId);

        // if product not found, return false
        if (!productOpt.isPresent()) {
            return false;
        }

        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));

        // if user not found, return false
        if (!userOpt.isPresent()) {
            return false;
        }

        User user = userOpt.get();
        Product product = productOpt.get();
        cartItemRepository.deleteByUserAndProduct(user, product);
        return true;
    }

    // find all the items in the cart for a user
    public List<CartItem> getAllCartItems(String userId) {
        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));

        // if user not found, return false
        if (!userOpt.isPresent()) {
            return new ArrayList<CartItem>();
        }

        User user = userOpt.get();
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        return cartItems;
    }

    public void clearCart(String userId) {
        userRepository.findById(Long.valueOf(userId)).ifPresent(user ->
                cartItemRepository.deleteByUser(user)
        );
    }
}

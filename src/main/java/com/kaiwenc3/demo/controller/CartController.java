package com.kaiwenc3.demo.controller;

import com.kaiwenc3.demo.entity.CartItem;
import com.kaiwenc3.demo.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.kaiwenc3.demo.dto.CartItemRequest;
import com.kaiwenc3.demo.service.CartService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(@RequestHeader("X-User-Id") String userId, @RequestBody CartItemRequest cartItemRequest) {
        if (!cartService.addToCart(userId, cartItemRequest)) {
            return ResponseEntity.badRequest().body("Product not found or insufficient stock or User not found");
        }
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    // remove items from cart
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<String> removeFromCart(@RequestHeader("X-User-Id") String userId, @PathVariable Long productId) {
        if (!cartService.removeItemFromCart(userId, productId)) {
            return ResponseEntity.badRequest().body("Product not found in cart or User not found");
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // find all items in cart for a user
    @GetMapping
    public ResponseEntity<List<CartItem>> getCartItems(@RequestHeader("X-User-Id") String userId) {
        List<CartItem> cartItems = cartService.getAllCartItems(userId);
        return ResponseEntity.ok(cartItems);
    }
}

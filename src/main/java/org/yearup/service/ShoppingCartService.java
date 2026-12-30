package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);
        ShoppingCart shoppingCart = new ShoppingCart();
        for(CartItem row: rows){
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(productService.getById(row.getProductId()));
            item.setQuantity(row.getQuantity());
            shoppingCart.add(item);
        }
        return shoppingCart;
    }

    // add additional methods here
    public ShoppingCart addProduct(int userId, int productId){
        CartItem cartItem = findItem(userId,productId);
        if(cartItem == null){
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
        }else {
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        }

        shoppingCartRepository.save(cartItem);

        return getByUserId(userId);
    }

    public ShoppingCart updateQuantity(int userId,int productId,int quantity){
        // only updating if item already in cart
        CartItem item = findItem(userId,productId);

        if(item !=null && quantity > 0 ){
            item.setQuantity(quantity);
            shoppingCartRepository.save(item);
        }

        return getByUserId(userId);
    }
    @Transactional
    public ShoppingCart clearCart(int userId){
        shoppingCartRepository.deleteByUserId(userId);
        return new ShoppingCart();
    }

    private CartItem findItem(int userID, int productId){
        for (CartItem cartItem : shoppingCartRepository.findByUserId(userID)) {
            if(cartItem.getProductId() == productId){
                return cartItem;
            }
        }
        return null;
    }

}

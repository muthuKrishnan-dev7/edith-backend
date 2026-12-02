package com.backend.Products.Core.Product.Controller;

import com.backend.Products.Catalog.Categories.DTOs.GetCategory;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetProduct;
import com.backend.Products.Core.Product.Service.UserProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-product")
public class UserProductController {

    private final UserProductService userProductService;

    public UserProductController(UserProductService userProductService) {
        this.userProductService = userProductService;
    }

    @GetMapping("/getAllProduct")
    public ResponseEntity<List<GetProduct>> getAllProduct(){
        List<GetProduct> products = userProductService.getAllProduct();
        return ResponseEntity.ok().body(products);
    }

    @GetMapping("/getProductById/{productId}")
    public ResponseEntity<GetProduct> getProductById(@PathVariable Long productId){
        GetProduct products = userProductService.getProductById(productId);
        return ResponseEntity.ok().body(products);
    }

    @GetMapping("/getCategories")  // For product search - category, subcategory
    public ResponseEntity<List<GetCategory>> getCategoryLists(){
        List<GetCategory> response = userProductService.getCategoryLists();
        return ResponseEntity.ok().body(response);
    }


//    @GetMapping("/getOptions")  // Options for search filter - color, gender, price-range
//    @GetMapping("/getProductByFilter-?")
//    @GetMapping("/getProductByKeyword")

//    @PostMapping("/add-cart") // By id
//    @GetMapping("/get-cartproduct")
//    @PatchMapping("/cart-qtyupdate")  // By id
//    @DeleteMapping("/delete-cartitem") // By id
//    @DeleteMapping("/delete-cartproduct") // By All
//
//    @PostMapping("/add-wishlist")  // By id
//    @GetMapping("/get-wishlist")  // By All
//    @DeleteMapping("/delete-wishlist")  // By id

}



//     GET    /products
//     GET    /products/{id}
//     GET    /products/filter
//     GET    /products/search
//
//     POST   /cart/items
//     GET    /cart
//     PATCH  /cart/items/{id}
//     DELETE /cart/items/{id}
//     DELETE /cart
//
//     POST   /wishlist/{productId}
//     GET    /wishlist
//     DELETE /wishlist/{productId}

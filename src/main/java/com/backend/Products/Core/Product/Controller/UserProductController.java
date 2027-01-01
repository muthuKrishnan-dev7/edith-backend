package com.backend.Products.Core.Product.Controller;

import com.backend.Products.Catalog.Categories.DTOs.GetCategory;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.ResponseSubCat;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.PageResponse;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.ProductResponse;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetProduct;
import com.backend.Products.Core.Product.DTOs.previewCheckout.PreviewCheckoutRequest;
import com.backend.Products.Core.Product.DTOs.previewCheckout.PreviewCheckoutResponse;
import com.backend.Products.Core.Product.Service.CheckoutService;
import com.backend.Products.Core.Product.Service.UserProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/product")
public class UserProductController {

    private final UserProductService userProductService;
    private final CheckoutService checkoutService;

    public UserProductController(UserProductService userProductService, CheckoutService checkoutService) {
        this.userProductService = userProductService;
        this.checkoutService = checkoutService;
    }

    // ====================== Fetch Product -✅ ======================
    @GetMapping("/fetchProducts")
    public ResponseEntity<PageResponse<ProductResponse>> fetchProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "new") String sort,
            @RequestParam(defaultValue = "all") String type
    ) {
        return ResponseEntity.ok(userProductService.fetchProducts(page, size, sort));
    }

    // ====================== Get Product By id -✅ ======================
    @GetMapping("/getProductById/{productId}")
    public ResponseEntity<GetProduct> getProductById(@PathVariable Long productId){
        GetProduct product = userProductService.getProductById(productId);
        return ResponseEntity.ok().body(product);
    }

    // ====================== Get SubCategories -✅ ======================

    @GetMapping("/getsubcategory")
    public ResponseEntity<List<ResponseSubCat>> getSubcategory(){
        List<ResponseSubCat> response = userProductService.getSubcategory();
        return ResponseEntity.ok().body(response);
    }

    // ====================== Get SubCategories -✅ ======================
    @PostMapping("/preview-checkout")
    public ResponseEntity<PreviewCheckoutResponse> preview(
            @Valid @RequestBody PreviewCheckoutRequest request) {
        return ResponseEntity.ok(checkoutService.preview(request));
    }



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

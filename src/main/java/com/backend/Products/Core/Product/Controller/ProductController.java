package com.backend.Products.Core.Product.Controller;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.AddProductRequest;
import com.backend.Products.Core.Product.DTOs.EditProductRequest.EditProductRequest;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetProduct;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.PageResponse;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.ProductResponse;
import com.backend.Products.Core.Product.DTOs.ProductForm.ResponseProductForm;
import com.backend.Products.Core.Product.Service.ProductFormService;
import com.backend.Products.Core.Product.Service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService serv;
    private final ProductFormService productFormService;

    public ProductController(ProductService serv, ProductFormService productFormService) {
        this.serv = serv;
        this.productFormService = productFormService;
    }

    // ====================== Add New Product -✅ ======================
    @PostMapping(value = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseMsg> addProduct(
            @Valid @RequestPart("product") AddProductRequest request,
            @RequestPart("images") List<MultipartFile> images) {
        ApiResponseMsg response = serv.addProduct(request, images);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ====================== Edit Product -✅ ======================
    @PatchMapping("/editProduct")
    public ResponseEntity<ApiResponseMsg> editProduct(@RequestBody EditProductRequest request) {
        ApiResponseMsg response = serv.editProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ====================== Fetch Product -✅ ======================
    @GetMapping("/fetchProducts")
    @PreAuthorize("hasAnyRole('STORE_OWNER','STORE_STAFF')")
    public ResponseEntity<PageResponse<ProductResponse>> fetchProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "new") String sort) {

        return ResponseEntity.ok(serv.fetchProducts(page, size, sort));
    }

    // ====================== Get Product By Id ======================
    @GetMapping("/getProductById")
    public ResponseEntity<GetProduct> getProductById(@RequestParam Long productId){
        GetProduct product = serv.getProductById(productId);
        return ResponseEntity.ok().body(product);
    }

    // ====================== Delete Product ======================
    @DeleteMapping("/deleteVariant")
    public ResponseEntity<ApiResponseMsg> deleteVariant(@RequestParam Long productId,
                                                        @RequestParam Long variantId) {
        ApiResponseMsg response = serv.deleteVariant(productId, variantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/deleteProduct")
    public ResponseEntity<ApiResponseMsg> deleteProduct(@RequestParam Long productId){
        ApiResponseMsg responseMsg = serv.deleteProduct(productId);
        return ResponseEntity.ok().body(responseMsg);
    }

    // ====================== Get Form Options ======================
    @GetMapping("/form-options")
    public ResponseEntity<ResponseProductForm> getFormOptions(){
        ResponseProductForm response = productFormService.getFormOptions();
        return ResponseEntity.ok().body(response);
    }

}

package com.backend.Products.Catalog.Categories.SubCategory;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.RequestSubCat;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.ResponseSubCat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/subcategory")
public class SubCategoryController {

    private final SubCategoryService serv;

    public SubCategoryController(SubCategoryService serv) {
        this.serv = serv;
    }

    @PostMapping("/addsubcategory")
    public ResponseEntity<ApiResponseMsg> addSubCategory(@RequestBody RequestSubCat request){
        ApiResponseMsg response = serv.addSubCategory(request);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/deletesubcategory")
    public ResponseEntity<ApiResponseMsg> deleteSubcategory(@RequestParam Long id){
        ApiResponseMsg responseMsg = serv.deleteSubcategory(id);
        return ResponseEntity.ok().body(responseMsg);
    }


}

package com.backend.Products.Catalog.Categories.DTOs;

import java.util.List;

public record GetCategory(
        Long categoryId,
        String categoryName,
        List<GetSubCategory> subCategoryList
) {
}

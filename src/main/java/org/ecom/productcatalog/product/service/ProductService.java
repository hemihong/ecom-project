package org.ecom.productcatalog.product.service;

import org.ecom.productcatalog.product.dto.ProductCreateDTO;
import org.ecom.productcatalog.product.dto.ProductDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {

    ProductDTO createProduct(ProductCreateDTO dto, MultipartFile image) throws IOException;

    ProductDTO updateProduct(Long id, ProductCreateDTO dto, MultipartFile image) throws IOException;

    ProductDTO getProduct(Long id);

    List<ProductDTO> getAllProducts();

    void deleteProduct(Long id);
}

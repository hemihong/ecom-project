package org.ecom.productcatalog.product.service;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.product.dto.ProductCreateDTO;
import org.ecom.productcatalog.product.dto.ProductDTO;
import org.ecom.productcatalog.product.entities.Category;
import org.ecom.productcatalog.product.entities.Product;
import org.ecom.productcatalog.product.repository.CategoryRepository;
import org.ecom.productcatalog.product.repository.ProductRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StorageService storageService;

    @Override
    public ProductDTO createProduct(ProductCreateDTO dto, MultipartFile image) throws IOException {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        product.setCategory(category);

        if (image != null) {
            String url = storageService.store(image, "products");
            product.setImageUrl(url);
        }

        Product saved = productRepository.save(product);

        return convertToDTO(saved);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductCreateDTO dto, MultipartFile image) throws IOException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        BeanUtils.copyProperties(dto, product, "id");

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        product.setCategory(category);

        if (image != null) {
            String url = storageService.store(image, "products");
            product.setImageUrl(url);
        }

        Product saved = productRepository.save(product);

        return convertToDTO(saved);
    }

    @Override
    public ProductDTO getProduct(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return convertToDTO(p);
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    private ProductDTO convertToDTO(Product p) {
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(p, dto);
        dto.setCategoryName(p.getCategory().getName());
        return dto;
    }
}

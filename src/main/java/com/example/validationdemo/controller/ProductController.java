package com.example.validationdemo.controller;

import com.example.validationdemo.model.Product;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private List<Product> productList = new ArrayList<>();

    @GetMapping("")
    public String showList(Model model) {
        model.addAttribute("products", productList);
        return "product-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        return "product-create";
    }

    @PostMapping("/save")
    public String saveProduct(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        // Validate file upload
        if (file.isEmpty()) {
            result.rejectValue("image", "error.product", "Không có tệp nào được chọn");
        }

        if (result.hasErrors()) {
            return "product-create";
        }

        // Upload folder
        String uploadDir = "src/main/resources/static/images/";
        File folder = new File(uploadDir);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        // Save file
        String fileName = file.getOriginalFilename();
        Path path = Paths.get(uploadDir + fileName);
        Files.write(path, file.getBytes());

        // Save product
        product.setImage(fileName);
        product.setId(productList.size() + 1);
        productList.add(product);

        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") int id) {
        productList.removeIf(p -> p.getId() == id);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable("id") int id, Model model) {
        for (Product p : productList) {
            if (p.getId() == id) {
                model.addAttribute("product", p);
                return "product-edit";
            }
        }
        return "redirect:/products";
    }

    @PostMapping("/update")
    public String updateProduct(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        if (result.hasErrors()) {
            return "product-edit";
        }

        // If user uploads new file
        if (!file.isEmpty()) {
            String uploadDir = "src/main/resources/static/images/";
            File folder = new File(uploadDir);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            String fileName = file.getOriginalFilename();
            Path path = Paths.get(uploadDir + fileName);
            Files.write(path, file.getBytes());

            product.setImage(fileName);
        }

        // Update product in list
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getId() == product.getId()) {
                productList.set(i, product);
                break;
            }
        }

        return "redirect:/products";
    }
}

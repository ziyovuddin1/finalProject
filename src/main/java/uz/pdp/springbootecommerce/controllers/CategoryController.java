package uz.pdp.springbootecommerce.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.springbootecommerce.service.interfaces.CategoryService;

import static uz.pdp.springbootecommerce.utils.AppConstants.*;

@RestController
@RequestMapping(API_PATH + API_VERSION + "/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
}

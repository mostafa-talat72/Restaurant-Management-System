package com.restauranttablereservationapi.restaurantmanagementsystem;

import com.restauranttablereservationapi.restaurantmanagementsystem.controller.ProductController;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.ProductRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Web slice only: no JPA and no datasource, so nothing reaches Oracle EWALLET.
// MessageResolver is a plain @Component, so the slice filter skips it and it has to be
// imported by name: GlobalExceptionHandler takes it in its constructor.
@WebMvcTest(controllers = ProductController.class)
@Import(MessageResolver.class)
class ProductValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void invalidFieldIsReportedWithTheEnglishBundleText() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "en")
                        .content("""
                                {"name":{"en":"Burger","ar":"برجر"},"price":-5,"categoryId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.errors.price").value("Product price must be greater than zero"));
    }

    @Test
    void theSameCodeComesBackInArabicForAnArabicClient() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "ar")
                        .content("""
                                {"name":{"ar":"برجر"},"price":-5,"categoryId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.errors.price").value("سعر المنتج يجب أن يكون أكبر من صفر"));
    }

    // The unresolved-key case: without the {} braces the literal key is returned.
    @Test
    void aKeyWithoutBracesWouldLeakTheRawCode() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "en")
                        .content("""
                                {"price":10,"categoryId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.errors.name").value("Product name is required"));
    }

    // Bulk payload: element constraints must be checked, not just the list itself.
    @Test
    void bulkBodyValidatesEachElement() throws Exception {
        mockMvc.perform(post("/products/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "en")
                        .content("""
                                [
                                  {"name":{"en":"Cola"},"price":15,"categoryId":1,"statusId":1},
                                  {"name":{"en":"Burger"},"price":-5,"categoryId":1,"statusId":1}
                                ]
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.errors.length()").value(1));
    }

    @Test
    void aValidPayloadReachesTheService() throws Exception {
        given(productService.saveProduct(any(ProductRequestDTO.class)))
                .willReturn(new ProductFormDTO(1L, Map.of("en", "Burger", "ar", "برجر"), null, null, new BigDecimal("12.50"), null, null));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":{"en":"Burger","ar":"برجر"},"price":12.50,"categoryId":1,"statusId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name.en").value("Burger"))
                .andExpect(jsonPath("$.name.ar").value("برجر"));
    }

    // The handler-side texts: the advice only knows the error.* key, resolve() translates it
    // from LocaleContextHolder, which the request header already filled.
    @Test
    void theHandlerOwnTextFollowsTheRequestLanguage() throws Exception {
        mockMvc.perform(get("/products/abc").header("Accept-Language", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value abc for parameter id"));

        mockMvc.perform(get("/products/abc").header("Accept-Language", "ar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("القيمة abc غير صالحة للمعامل id"));
    }

    @Test
    void aRequiredQueryParamGetsTheBundleText() throws Exception {
        mockMvc.perform(delete("/products").header("Accept-Language", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Missing required parameter: id"));
    }

    // A business-rule error that names a field: the field map is the payload and
    // the text is not repeated in "message".
    @Test
    void aFieldBusinessErrorCarriesTheFieldAndNoMessage() throws Exception {
        given(productService.saveProduct(any(ProductRequestDTO.class)))
                .willThrow(new BadRequestException("name", "Product name Burger already exists"));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":{"en":"Burger"},"price":12.50,"categoryId":1,"statusId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.errors.name").value("Product name Burger already exists"));
    }

    // What the advice does NOT translate: a service-thrown NotFoundException travels as-is,
    // because the service resolved the text already.
    @Test
    void aServiceThrownMessageIsReturnedUnchanged() throws Exception {
        given(productService.getProductById(5L))
                .willThrow(new NotFoundException("المنتج رقم 5 غير موجود"));

        mockMvc.perform(get("/products/5").header("Accept-Language", "ar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("المنتج رقم 5 غير موجود"));
    }
}

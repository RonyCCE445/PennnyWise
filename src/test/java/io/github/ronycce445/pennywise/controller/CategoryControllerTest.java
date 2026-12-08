
package io.github.ronycce445.pennywise.controller;


import org.mockito.Mockito;
import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.GlobalExceptionHandler;
import io.github.ronycce445.pennywise.service.CategoryService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import(GlobalExceptionHandler.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void shouldCreateCategoryAndReturn201() throws Exception {

        Category category = Mockito.mock(Category.class);
        when(category.getId()).thenReturn(1L);
        when(category.getName()).thenReturn("Food");
        when(category.getType()).thenReturn(TransactionType.EXPENSE);
        when(category.getDescription()).thenReturn("Food expenses");

        when(categoryService.createCategory(any(Category.class)))
                .thenReturn(category);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Food",
                                    "type": "EXPENSE",
                                    "description": "Food expenses"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.description").value("Food expenses"));

        verify(categoryService).createCategory(any(Category.class));
    }

    @Test
    void shouldRejectInvalidCategoryRequest() throws Exception {

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "description": "Invalid category"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation Failed"))
                .andExpect(jsonPath("$.details.name").exists())
                .andExpect(jsonPath("$.details.type").exists());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldUpdateCategoryAndReturn200() throws Exception {

        Category updatedCategory = Mockito.mock(Category.class);
        when(updatedCategory.getId()).thenReturn(1L);
        when(updatedCategory.getName()).thenReturn("Dining");
        when(updatedCategory.getType()).thenReturn(TransactionType.EXPENSE);
        when(updatedCategory.getDescription())
                .thenReturn("Restaurant and dining expenses");

        when(categoryService.updateCategory(eq(1L), any(Category.class)))
                .thenReturn(updatedCategory);

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Dining",
                                    "type": "EXPENSE",
                                    "description": "Restaurant and dining expenses"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dining"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.description")
                        .value("Restaurant and dining expenses"));

        verify(categoryService).updateCategory(eq(1L), any(Category.class));
    }

    @Test
    void shouldDeleteCategoryAndReturn204() throws Exception {

        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(categoryService).deleteCategory(1L);
    }
}

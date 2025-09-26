package poo2.estoque.orders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import poo2.estoque.orders.controller.OrderController;
import poo2.estoque.orders.exception.ResourceNotFoundException;
import poo2.estoque.orders.service.OrderService;

@WebMvcTest(controllers = OrderController.class)
class GlobalExceptionHandlerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private OrderService orderService;

  @TestConfiguration
  static class MockConfig {
    @Bean
    OrderService orderService() {
      return Mockito.mock(OrderService.class);
    }
  }

  @Test
  @DisplayName("Deve retornar 400 com corpo padrao ao validar POST /orders")
  void shouldReturn400OnValidationErrors() throws Exception {
    String invalidBody = "{\n" +
        "  \"items\": []\n" +
        "}";

    mockMvc.perform(post("/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .content(invalidBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.errors.items").exists())
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  @DisplayName("Deve retornar 404 com corpo padrao ao buscar pedido inexistente")
  void shouldReturn404OnResourceNotFound() throws Exception {
    when(orderService.get(999L)).thenThrow(new ResourceNotFoundException("Pedido não encontrado"));

    mockMvc.perform(get("/orders/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Pedido não encontrado"))
        .andExpect(jsonPath("$.timestamp").exists());
  }
}



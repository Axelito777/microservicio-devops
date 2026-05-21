package com.smartlogix.ms_inventario.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlogix.ms_inventario.dto.ProductoRequest;
import com.smartlogix.ms_inventario.dto.ProductoResponse;
import com.smartlogix.ms_inventario.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@ActiveProfiles("test")
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductoResponse responseEjemplo() {
        return new ProductoResponse(
                "abc-123", "Tornillo M8", "Tornillo métrico M8",
                new BigDecimal("0.50"), 100, 10,
                "bodega-1", "prov-1", LocalDateTime.now()
        );
    }

    @Test
    void listar_retornaListaYStatus200() throws Exception {
        when(productoService.listar()).thenReturn(List.of(responseEjemplo()));

        mockMvc.perform(get("/api/inventario/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Tornillo M8"))
                .andExpect(jsonPath("$[0].stock").value(100));
    }

    @Test
    void obtener_retornaProductoYStatus200() throws Exception {
        when(productoService.obtener("abc-123")).thenReturn(responseEjemplo());

        mockMvc.perform(get("/api/inventario/productos/abc-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc-123"))
                .andExpect(jsonPath("$.nombre").value("Tornillo M8"));
    }

    @Test
    void crear_retornaProductoCreado() throws Exception {
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Tornillo M8");
        request.setDescripcion("Tornillo métrico M8");
        request.setPrecio(new BigDecimal("0.50"));
        request.setStock(100);
        request.setStockMinimo(10);
        request.setBodegaId("bodega-1");
        request.setProveedorId("prov-1");

        when(productoService.crear(any(ProductoRequest.class)))
                .thenReturn(responseEjemplo());

        mockMvc.perform(post("/api/inventario/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Tornillo M8"));
    }

    @Test
    void obtener_retorna404CuandoProductoNoExiste() throws Exception {
        when(productoService.obtener("no-existe"))
                .thenThrow(new RuntimeException("Producto no encontrado"));

        mockMvc.perform(get("/api/inventario/productos/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Producto no encontrado"));
    }

    @Test
    void bajoStock_retornaListaYStatus200() throws Exception {
        when(productoService.bajoStock()).thenReturn(List.of(responseEjemplo()));

        mockMvc.perform(get("/api/inventario/productos/bajo-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stock").value(100));
    }
}

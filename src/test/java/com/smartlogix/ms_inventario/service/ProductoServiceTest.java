package com.smartlogix.ms_inventario.service;

import com.smartlogix.ms_inventario.dto.ProductoRequest;
import com.smartlogix.ms_inventario.dto.ProductoResponse;
import com.smartlogix.ms_inventario.model.Producto;
import com.smartlogix.ms_inventario.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoEjemplo;

    @BeforeEach
    void setUp() {
        productoEjemplo = new Producto();
        productoEjemplo.setId("abc-123");
        productoEjemplo.setNombre("Tornillo M8");
        productoEjemplo.setDescripcion("Tornillo métrico M8 x 20mm");
        productoEjemplo.setPrecio(new BigDecimal("0.50"));
        productoEjemplo.setStock(100);
        productoEjemplo.setStockMinimo(10);
        productoEjemplo.setBodegaId("bodega-1");
        productoEjemplo.setProveedorId("prov-1");
        productoEjemplo.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void listar_devuelveListaConTodosLosProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(productoEjemplo));

        List<ProductoResponse> resultado = productoService.listar();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Tornillo M8");
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void obtener_lanzaExcepcionCuandoProductoNoExiste() {
        when(productoRepository.findById("id-inexistente"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtener("id-inexistente"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Producto no encontrado");
    }

    @Test
    void crear_guardaYRetornaProductoConDatosCorrectos() {
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Tuerca M8");
        request.setDescripcion("Tuerca métrica M8");
        request.setPrecio(new BigDecimal("0.25"));
        request.setStock(200);
        request.setStockMinimo(20);
        request.setBodegaId("bodega-1");
        request.setProveedorId("prov-2");

        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse response = productoService.crear(request);

        assertThat(response.getNombre()).isEqualTo("Tuerca M8");
        assertThat(response.getStock()).isEqualTo(200);
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void actualizarStock_lanzaExcepcionCuandoStockResultanteEsNegativo() {
        productoEjemplo.setStock(3);
        when(productoRepository.findById("abc-123"))
                .thenReturn(Optional.of(productoEjemplo));

        assertThatThrownBy(() -> productoService.actualizarStock("abc-123", -10))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Stock insuficiente");

        verify(productoRepository, never()).save(any());
    }

    @Test
    void actualizarStock_actualizaCorrectamenteCuandoHayStockSuficiente() {
        productoEjemplo.setStock(50);
        when(productoRepository.findById("abc-123"))
                .thenReturn(Optional.of(productoEjemplo));
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse response = productoService.actualizarStock("abc-123", -20);

        assertThat(response.getStock()).isEqualTo(30);
    }
}

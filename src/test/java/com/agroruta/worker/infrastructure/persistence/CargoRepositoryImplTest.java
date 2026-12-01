package com.agroruta.worker.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.agroruta.worker.domain.Cargo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("CargoRepositoryImpl - Pruebas Unitarias")
class CargoRepositoryImplTest {

    @Mock
    private JpaCargoRepository jpa;

    @InjectMocks
    private CargoRepositoryImpl repository;

    private Cargo cargoBase;
    private CargoEntity entityBase;

    @BeforeEach
    void setUp() {
        cargoBase = new Cargo(1L, "Operario", "Cargo operario", new BigDecimal("80000"), true);

        entityBase = new CargoEntity();
        entityBase.setId(1L);
        entityBase.setNombre("Operario");
        entityBase.setDescripcion("Cargo operario");
        entityBase.setValorJornal(new BigDecimal("80000"));
        entityBase.setActivo(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  guardar
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("guardar()")
    class Guardar {

        @Test
        @DisplayName("Debe guardar y retornar el cargo mapeado al dominio")
        void debeGuardarYRetornarCargoMapeado() {
            when(jpa.save(any(CargoEntity.class))).thenReturn(entityBase);

            Cargo resultado = repository.guardar(cargoBase);

            assertNotNull(resultado);
            assertEquals(1L, resultado.getId());
            assertEquals("Operario", resultado.getNombre());
            assertEquals("Cargo operario", resultado.getDescripcion());
            assertEquals(new BigDecimal("80000"), resultado.getValorJornal());
            assertTrue(resultado.isActivo());
            verify(jpa, times(1)).save(any(CargoEntity.class));
        }

        @Test
        @DisplayName("Debe guardar y retornar correctamente un cargo inactivo")
        void debeGuardarCargoInactivo() {
            CargoEntity entityInactivo = new CargoEntity();
            entityInactivo.setId(2L);
            entityInactivo.setNombre("Supervisor");
            entityInactivo.setDescripcion("Cargo supervisor");
            entityInactivo.setValorJornal(new BigDecimal("120000"));
            entityInactivo.setActivo(false);

            Cargo cargoInactivo = new Cargo(2L, "Supervisor", "Cargo supervisor", new BigDecimal("120000"), false);

            when(jpa.save(any(CargoEntity.class))).thenReturn(entityInactivo);

            Cargo resultado = repository.guardar(cargoInactivo);

            assertNotNull(resultado);
            assertEquals("Supervisor", resultado.getNombre());
            assertFalse(resultado.isActivo());
            verify(jpa, times(1)).save(any(CargoEntity.class));
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  buscarPorId
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("Debe retornar Optional con el cargo mapeado cuando el id existe")
        void debeRetornarOptionalConCargoSiIdExiste() {
            when(jpa.findById(1L)).thenReturn(Optional.of(entityBase));

            Optional<Cargo> resultado = repository.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(1L, resultado.get().getId());
            assertEquals("Operario", resultado.get().getNombre());
            assertEquals(new BigDecimal("80000"), resultado.get().getValorJornal());
            assertTrue(resultado.get().isActivo());
            verify(jpa, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Debe retornar Optional vacío cuando el id no existe")
        void debeRetornarOptionalVacioSiIdNoExiste() {
            when(jpa.findById(99L)).thenReturn(Optional.empty());

            Optional<Cargo> resultado = repository.buscarPorId(99L);

            assertTrue(resultado.isEmpty());
            verify(jpa, times(1)).findById(99L);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  listarActivos
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("listarActivos()")
    class ListarActivos {

        @Test
        @DisplayName("Debe retornar solo los cargos con activo=true mapeados al dominio")
        void debeRetornarSoloCargosActivos() {
            when(jpa.findByActivoTrue()).thenReturn(List.of(entityBase));

            List<Cargo> resultado = repository.listarActivos();

            assertEquals(1, resultado.size());
            assertEquals("Operario", resultado.get(0).getNombre());
            assertTrue(resultado.get(0).isActivo());
            verify(jpa, times(1)).findByActivoTrue();
        }

        @Test
        @DisplayName("Debe retornar lista vacía si no hay cargos activos")
        void debeRetornarListaVaciaSiNoHayActivos() {
            when(jpa.findByActivoTrue()).thenReturn(List.of());

            List<Cargo> resultado = repository.listarActivos();

            assertTrue(resultado.isEmpty());
            verify(jpa, times(1)).findByActivoTrue();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  eliminar
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("eliminar()")
    class Eliminar {

        @Test
        @DisplayName("Debe delegar la eliminación al repositorio JPA con el id correcto")
        void debeDelegarEliminacionAlJpa() {
            doNothing().when(jpa).deleteById(1L);

            repository.eliminar(1L);

            verify(jpa, times(1)).deleteById(1L);
        }
    }
}

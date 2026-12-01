package com.agroruta.worker.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.agroruta.worker.domain.Labor;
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
@DisplayName("LaborRepositoryImpl - Pruebas Unitarias")
class LaborRepositoryImplTest {

    @Mock
    private JpaLaborRepository jpa;

    @InjectMocks
    private LaborRepositoryImpl repository;

    private Labor actividadBase;
    private LaborEntity entityBase;

    @BeforeEach
    void setUp() {
        actividadBase = new Labor(1L, "Fumigación", "Aplicación de pesticidas");

        entityBase = new LaborEntity();
        entityBase.setId(1L);
        entityBase.setNombre("Fumigación");
        entityBase.setDescripcion("Aplicación de pesticidas");
        entityBase.setActiva(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  guardar
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("guardar()")
    class Guardar {

        @Test
        @DisplayName("Debe guardar y retornar la actividad mapeada al dominio")
        void debeGuardarYRetornarActividadMapeada() {
            when(jpa.save(any(LaborEntity.class))).thenReturn(entityBase);

            Labor resultado = repository.guardar(actividadBase);

            assertNotNull(resultado);
            assertEquals(1L, resultado.getId());
            assertEquals("Fumigación", resultado.getNombre());
            assertEquals("Aplicación de pesticidas", resultado.getDescripcion());
            assertTrue(resultado.isActiva());
            verify(jpa, times(1)).save(any(LaborEntity.class));
        }

        @Test
        @DisplayName("Debe guardar y retornar correctamente una actividad desactivada")
        void debeGuardarActividadDesactivada() {
            LaborEntity entityInactiva = new LaborEntity();
            entityInactiva.setId(2L);
            entityInactiva.setNombre("Riego");
            entityInactiva.setDescripcion("Riego por goteo");
            entityInactiva.setActiva(false);

            Labor actividadInactiva = new Labor(2L, "Riego", "Riego por goteo");
            actividadInactiva.desactivar();

            when(jpa.save(any(LaborEntity.class))).thenReturn(entityInactiva);

            Labor resultado = repository.guardar(actividadInactiva);

            assertNotNull(resultado);
            assertEquals("Riego", resultado.getNombre());
            assertFalse(resultado.isActiva());
            verify(jpa, times(1)).save(any(LaborEntity.class));
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  buscarPorId
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("Debe retornar Optional con la actividad mapeada cuando el id existe")
        void debeRetornarOptionalConActividadSiIdExiste() {
            when(jpa.findById(1L)).thenReturn(Optional.of(entityBase));

            Optional<Labor> resultado = repository.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(1L, resultado.get().getId());
            assertEquals("Fumigación", resultado.get().getNombre());
            assertTrue(resultado.get().isActiva());
            verify(jpa, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Debe retornar Optional vacío cuando el id no existe")
        void debeRetornarOptionalVacioSiIdNoExiste() {
            when(jpa.findById(99L)).thenReturn(Optional.empty());

            Optional<Labor> resultado = repository.buscarPorId(99L);

            assertTrue(resultado.isEmpty());
            verify(jpa, times(1)).findById(99L);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  listarActivas
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("listarActivas()")
    class ListarActivas {

        @Test
        @DisplayName("Debe retornar solo las actividades con activa=true mapeadas al dominio")
        void debeRetornarSoloActividadesActivas() {
            when(jpa.findByActivaTrue()).thenReturn(List.of(entityBase));

            List<Labor> resultado = repository.listarActivas();

            assertEquals(1, resultado.size());
            assertEquals("Fumigación", resultado.get(0).getNombre());
            assertTrue(resultado.get(0).isActiva());
            verify(jpa, times(1)).findByActivaTrue();
        }

        @Test
        @DisplayName("Debe retornar lista vacía si no hay actividades activas")
        void debeRetornarListaVaciaSiNoHayActivas() {
            when(jpa.findByActivaTrue()).thenReturn(List.of());

            List<Labor> resultado = repository.listarActivas();

            assertTrue(resultado.isEmpty());
            verify(jpa, times(1)).findByActivaTrue();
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

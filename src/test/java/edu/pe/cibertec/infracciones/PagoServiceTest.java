package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.*;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PagoServiceTest {

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private PagoRepository pagoRepository;

    @InjectMocks
    private PagoServiceImpl pagoService;

    @Captor
    private ArgumentCaptor<Pago> pagoCaptor;

    @Test
    void procesarPago_debeAplicarDescuento20() {
        Long multaId = 1L;
        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setMonto(500.00);
        multa.setFechaEmision(LocalDate.now());
        multa.setFechaVencimiento(LocalDate.now().plusDays(10));
        multa.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multa));

        pagoService.procesarPago(multaId);

        verify(pagoRepository).save(pagoCaptor.capture());
        Pago pagoRealizado = pagoCaptor.getValue();

        assertEquals(400.00, pagoRealizado.getMontoPagado());
        assertEquals(100.00, pagoRealizado.getDescuentoAplicado());
        assertEquals(EstadoMulta.PAGADA, multa.getEstado());
    }

    @Test
    void procesarPago_debeAplicarRecargo_cuandoEstaVencida() {
        Long multaId = 2L;
        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setMonto(500.00);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setFechaEmision(LocalDate.now().minusDays(12));
        multa.setFechaVencimiento(LocalDate.now().minusDays(2));

        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multa));

        pagoService.procesarPago(multaId);

        verify(pagoRepository, times(1)).save(pagoCaptor.capture());
        Pago pagoCapturado = pagoCaptor.getValue();

        assertEquals(75.00, pagoCapturado.getRecargo());
        assertEquals(0.00, pagoCapturado.getDescuentoAplicado());
        assertEquals(575.00, pagoCapturado.getMontoPagado());
    }
}
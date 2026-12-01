package com.uni.reservalab.service;

import com.uni.reservalab.dao.ReservaDAO;
import com.uni.reservalab.model.UsoHora;
import com.uni.reservalab.model.UsoLaboratorio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Reporte de uso de los laboratorios por periodo (CU-06). */
public class ReporteService {

    private static final long MAX_DIAS = 366;

    private final ReservaDAO reservaDAO;

    public ReporteService(ReservaDAO reservaDAO) {
        this.reservaDAO = reservaDAO;
    }

    public List<UsoLaboratorio> usoPorLaboratorio(LocalDate desde, LocalDate hasta) {
        long dias = validar(desde, hasta);
        double bloquesDisponibles = (double) dias * (ReservaService.HORA_CIERRE - ReservaService.HORA_APERTURA);
        List<UsoLaboratorio> resultado = new ArrayList<>();
        for (UsoLaboratorio u : reservaDAO.usoPorLaboratorio(desde, hasta)) {
            resultado.add(u.conOcupacion(100.0 * u.aprobadas() / bloquesDisponibles));
        }
        return resultado;
    }

    public List<UsoHora> usoPorHora(LocalDate desde, LocalDate hasta) {
        validar(desde, hasta);
        return reservaDAO.usoPorHora(desde, hasta);
    }

    private static long validar(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new NegocioException("Elige las fechas del periodo.");
        }
        if (hasta.isBefore(desde)) {
            throw new NegocioException("La fecha final no puede ser anterior a la inicial.");
        }
        long dias = ChronoUnit.DAYS.between(desde, hasta) + 1;
        if (dias > MAX_DIAS) {
            throw new NegocioException("El periodo no puede pasar de un año.");
        }
        return dias;
    }
}

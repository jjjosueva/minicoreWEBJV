package com.example.minicore.servicio;

import com.example.minicore.modelo.Regla;
import com.example.minicore.repositorio.ReglaRepository;
import com.example.minicore.repositorio.VentaRepository;
import com.example.minicore.repositorio.VendedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComisionService {

    @Autowired
    private VentaRepository ventaRepo;

    @Autowired
    private VendedorRepository vendedorRepo;

    @Autowired
    private ReglaRepository reglaRepo;

    public Map<String, Double> calcularComisiones(LocalDate desde, LocalDate hasta) {
        Map<String, Double> resultado = new HashMap<>();

        // Obtener ventas totales por vendedor
        List<Object[]> ventas = ventaRepo.sumarVentasPorVendedorEnRango(desde, hasta);

        // Obtener todas las reglas
        List<Regla> reglas = reglaRepo.findAll();

        for (Object[] fila : ventas) {
            Long vendedorId = (Long) fila[0];
            Double total = (Double) fila[1];

            double comision = 0;

            // Aplicar reglas
            for (Regla regla : reglas) {
                if (total >= regla.getMonto()) {
                    comision = total * regla.getPorcentaje() / 100;
                }
            }

            String nombreVendedor = vendedorRepo.findById(vendedorId)
                    .orElseThrow(() -> new IllegalArgumentException("Vendedor no encontrado"))
                    .getNombre();

            resultado.put(nombreVendedor, comision);
        }

        return resultado;
    }
}

package com.example.minicore.controladores;

import com.example.minicore.modelo.Venta;
import com.example.minicore.modelo.Vendedor;
import com.example.minicore.repositorio.VentaRepository;
import com.example.minicore.repositorio.VendedorRepository;
import com.example.minicore.servicio.ComisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Controller
public class ComisionController {

    @Autowired
    private ComisionService comisionService;

    @Autowired
    private VentaRepository ventaRepo;

    @Autowired
    private VendedorRepository vendedorRepo;

    @GetMapping("/")
    public String formulario(Model model) {
        model.addAttribute("resultado", null);
        model.addAttribute("venta", new Venta());
        model.addAttribute("vendedores", vendedorRepo.findAll());
        model.addAttribute("ventas", ventaRepo.findAll());
        return "comisiones";
    }

    @PostMapping("/calcular")
    public String calcular(
            @RequestParam("desde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam("hasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        Map<String, Double> resultado = comisionService.calcularComisiones(desde, hasta);
        model.addAttribute("resultado", resultado);
        model.addAttribute("venta", new Venta());
        model.addAttribute("vendedores", vendedorRepo.findAll());
        model.addAttribute("ventas", ventaRepo.findAll());
        return "comisiones";
    }

    @PostMapping("/agregar-venta")
    public String agregarVenta(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam("cantidad") double cantidad,
            @RequestParam("vendedorId") Long vendedorId
    ) {
        Vendedor vendedor = vendedorRepo.findById(vendedorId)
                .orElseThrow(() -> new IllegalArgumentException("Vendedor no encontrado"));
        Venta venta = new Venta();
        venta.setFecha(fecha);
        venta.setCantidad(cantidad);
        venta.setVendedor(vendedor);
        ventaRepo.save(venta);
        return "redirect:/";
    }
}

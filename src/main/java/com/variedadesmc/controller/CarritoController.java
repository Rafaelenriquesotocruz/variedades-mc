package com.variedadesmc.controller;

import com.variedadesmc.entity.DetallePedido;
import com.variedadesmc.entity.Pedido;
import com.variedadesmc.entity.Producto;
import com.variedadesmc.entity.Usuario;
import com.variedadesmc.repository.DetallePedidoRepository;
import com.variedadesmc.repository.PedidoRepository;
import com.variedadesmc.repository.ProductoRepository;
import com.variedadesmc.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class CarritoController {

    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private DetallePedidoRepository detallePedidoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @SuppressWarnings("unchecked")
    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {
        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        
        if (carrito == null || carrito.isEmpty()) {
            model.addAttribute("items", new ArrayList<>());
            model.addAttribute("total", BigDecimal.ZERO);
            model.addAttribute("titulo", "Carrito - Variedades M.C");
            return "carrito";
        }
        
        List<DetallePedido> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        
        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            Producto producto = productoRepository.findById(entry.getKey()).orElse(null);
            if (producto != null) {
                DetallePedido detalle = new DetallePedido();
                detalle.setProducto(producto);
                detalle.setCantidad(entry.getValue());
                detalle.setPrecioUnitario(producto.getPrecio());
                detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(entry.getValue())));
                items.add(detalle);
                total = total.add(detalle.getSubtotal());
            }
        }
        
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("titulo", "Mi Carrito");
        return "carrito";
    }
    
    @SuppressWarnings("unchecked")
    @PostMapping("/carrito/actualizar/{id}")
    public String actualizarCantidad(@PathVariable Long id, 
                                     @RequestParam int cantidad,
                                     HttpSession session,
                                     RedirectAttributes flash) {
        
        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        if (carrito != null) {
            if (cantidad <= 0) {
                carrito.remove(id);
                flash.addFlashAttribute("mensaje", "Producto eliminado del carrito");
            } else {
                Producto producto = productoRepository.findById(id).orElse(null);
                if (producto != null && producto.getStock() >= cantidad) {
                    carrito.put(id, cantidad);
                } else {
                    flash.addFlashAttribute("error", "Stock insuficiente");
                }
            }
            session.setAttribute("carrito", carrito);
        }
        
        return "redirect:/carrito";
    }
    
    @SuppressWarnings("unchecked")
    @GetMapping("/carrito/eliminar/{id}")
    public String eliminarDelCarrito(@PathVariable Long id,
                                     HttpSession session,
                                     RedirectAttributes flash) {
        
        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        if (carrito != null) {
            Producto producto = productoRepository.findById(id).orElse(null);
            carrito.remove(id);
            session.setAttribute("carrito", carrito);
            if (producto != null) {
                flash.addFlashAttribute("mensaje", "✅ " + producto.getNombre() + " eliminado del carrito");
            }
        }
        
        return "redirect:/carrito";
    }
    
    @GetMapping("/carrito/vaciar")
    public String vaciarCarrito(HttpSession session, RedirectAttributes flash) {
        session.removeAttribute("carrito");
        flash.addFlashAttribute("mensaje", "Carrito vaciado correctamente");
        return "redirect:/carrito";
    }
    
    @SuppressWarnings("unchecked")
    @PostMapping("/finalizar-compra")
    public String finalizarCompra(HttpSession session,
                                  @RequestParam String direccion,
                                  @RequestParam String metodoPago,
                                  RedirectAttributes flash) {
        
        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        
        if (carrito == null || carrito.isEmpty()) {
            flash.addFlashAttribute("error", "El carrito está vacío");
            return "redirect:/productos";
        }
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        
        if (usuario == null) {
            flash.addFlashAttribute("error", "Debes iniciar sesión para comprar");
            return "redirect:/login";
        }
        
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setClienteNombre(usuario.getNombre());
        pedido.setClienteTelefono(usuario.getTelefono());
        pedido.setClienteDireccion(direccion);
        pedido.setMetodoPago(metodoPago);
        pedido.setEstado("PENDIENTE");
        
        BigDecimal total = BigDecimal.ZERO;
        List<DetallePedido> detalles = new ArrayList<>();
        
        for (Map.Entry<Long, Integer> entry : carrito.entrySet()) {
            Producto producto = productoRepository.findById(entry.getKey()).orElse(null);
            if (producto != null && producto.getStock() >= entry.getValue()) {
                DetallePedido detalle = new DetallePedido();
                detalle.setPedido(pedido);
                detalle.setProducto(producto);
                detalle.setCantidad(entry.getValue());
                detalle.setPrecioUnitario(producto.getPrecio());
                detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(entry.getValue())));
                detalles.add(detalle);
                total = total.add(detalle.getSubtotal());
                
                producto.setStock(producto.getStock() - entry.getValue());
                productoRepository.save(producto);
            }
        }
        
        pedido.setTotal(total);
        pedido.setDetalles(detalles);
        pedidoRepository.save(pedido);
        
        for (DetallePedido detalle : detalles) {
            detalle.setPedido(pedido);
            detallePedidoRepository.save(detalle);
        }
        
        session.removeAttribute("carrito");
        
        flash.addFlashAttribute("mensaje", "✅ ¡Compra realizada con éxito! Pedido #" + pedido.getId());
        return "redirect:/pedidos";
    }
}
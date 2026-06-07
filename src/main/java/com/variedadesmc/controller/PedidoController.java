package com.variedadesmc.controller;

import com.variedadesmc.entity.Pedido;
import com.variedadesmc.entity.Usuario;
import com.variedadesmc.repository.PedidoRepository;
import com.variedadesmc.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;


    @GetMapping
    public String listarPedidosActivos(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        

        if (usuario != null && usuario.getRol().getNombre().equals("ADMIN")) {
            return "redirect:/pedidos/todos";
        }
        
        List<String> estadosActivos = List.of("PENDIENTE", "PAGADO", "ENVIADO");
        
        List<Pedido> pedidos = pedidoRepository.findByUsuario(usuario).stream()
                .filter(p -> estadosActivos.contains(p.getEstado()))
                .collect(Collectors.toList());
        
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("titulo", "Mis Pedidos Activos");
        model.addAttribute("seccion", "activos");
        return "pedidos/mis-pedidos";
    }
    

    @GetMapping("/historial")
    public String listarHistorial(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        

        if (usuario != null && usuario.getRol().getNombre().equals("ADMIN")) {
            return "redirect:/pedidos/todos";
        }
        
        List<String> estadosHistorial = List.of("ENTREGADO", "CANCELADO", "ARCHIVADO");
        
        List<Pedido> pedidos = pedidoRepository.findByUsuario(usuario).stream()
                .filter(p -> estadosHistorial.contains(p.getEstado()))
                .collect(Collectors.toList());
        
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("titulo", "Historial de Pedidos");
        model.addAttribute("seccion", "historial");
        return "pedidos/mis-pedidos";
    }
    

    @GetMapping("/todos")
    public String listarTodosPedidos(Model model) {
        List<Pedido> pedidos = pedidoRepository.findAll();
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("titulo", "Todos los Pedidos del Sistema");
        model.addAttribute("seccion", "todos");
        return "pedidos/mis-pedidos";
    }
    

    @GetMapping("/estado/{id}/{estado}")
    public String cambiarEstado(@PathVariable Long id, 
                                @PathVariable String estado,
                                RedirectAttributes flash) {
        
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        if (pedido == null) {
            flash.addFlashAttribute("error", "Pedido no encontrado");
            return "redirect:/pedidos/todos";
        }
        
        List<String> estadosPermitidos = List.of("PENDIENTE", "PAGADO", "ENVIADO", "ENTREGADO", "CANCELADO");
        
        if (estadosPermitidos.contains(estado)) {
            pedido.setEstado(estado);
            pedidoRepository.save(pedido);
            flash.addFlashAttribute("mensaje", "✅ Pedido #" + id + " actualizado a: " + estado);
        } else {
            flash.addFlashAttribute("error", "Estado no válido");
        }
        
        return "redirect:/pedidos/todos";
    }
    

    @GetMapping("/archivar/{id}")
    public String archivarPedido(@PathVariable Long id, RedirectAttributes flash) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        
        if (pedido == null) {
            flash.addFlashAttribute("error", "Pedido no encontrado");
            return "redirect:/pedidos/todos";
        }
        
        if (pedido.getEstado().equals("ENTREGADO") || pedido.getEstado().equals("CANCELADO")) {
            pedido.setEstado("ARCHIVADO");
            pedidoRepository.save(pedido);
            flash.addFlashAttribute("mensaje", "✅ Pedido #" + id + " archivado correctamente");
        } else {
            flash.addFlashAttribute("error", "❌ Solo se pueden archivar pedidos ENTREGADOS o CANCELADOS");
        }
        
        return "redirect:/pedidos/todos";
    }
    

    @GetMapping("/restaurar/{id}")
    public String restaurarPedido(@PathVariable Long id, RedirectAttributes flash) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        
        if (pedido == null) {
            flash.addFlashAttribute("error", "Pedido no encontrado");
            return "redirect:/pedidos/todos";
        }
        
        if (pedido.getEstado().equals("ARCHIVADO")) {
            pedido.setEstado("ENTREGADO");
            pedidoRepository.save(pedido);
            flash.addFlashAttribute("mensaje", "✅ Pedido #" + id + " restaurado correctamente");
        } else {
            flash.addFlashAttribute("error", "❌ Solo se pueden restaurar pedidos ARCHIVADOS");
        }
        
        return "redirect:/pedidos/todos";
    }
}
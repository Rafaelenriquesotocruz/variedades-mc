package com.variedadesmc.controller;

import com.variedadesmc.entity.Pedido;
import com.variedadesmc.repository.PedidoRepository;
import com.variedadesmc.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class SeguirPedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/seguir-pedido")
    public String mostrarFormulario() {
        return "seguir-pedido";
    }

    @PostMapping("/seguir-pedido/buscar")
    public String buscarPedidos(@RequestParam String email, Model model, RedirectAttributes flash) {
        

        var usuario = usuarioRepository.findByEmail(email);
        
        if (usuario.isEmpty()) {
            model.addAttribute("error", "No se encontró ningún usuario con ese correo electrónico");
            return "seguir-pedido";
        }
        

        List<Pedido> pedidos = pedidoRepository.findByUsuario(usuario.get());
        
        if (pedidos.isEmpty()) {
            model.addAttribute("error", "No tienes pedidos registrados");
        } else {
            model.addAttribute("pedidos", pedidos);
            model.addAttribute("mensaje", "Se encontraron " + pedidos.size() + " pedidos");
        }
        
        return "seguir-pedido";
    }
}
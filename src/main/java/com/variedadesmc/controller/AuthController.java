package com.variedadesmc.controller;

import com.variedadesmc.entity.Rol;
import com.variedadesmc.entity.Usuario;
import com.variedadesmc.repository.RolRepository;
import com.variedadesmc.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private RolRepository rolRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                           @RequestParam String nombre,
                           @RequestParam String password,
                           @RequestParam String telefono,
                           RedirectAttributes flash) {
        
        if (usuarioRepository.existsByEmail(email)) {
            flash.addFlashAttribute("error", "El correo ya está registrado");
            return "redirect:/register";
        }
        
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre(nombre);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setTelefono(telefono);
        

        Rol rolUsuario = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new RuntimeException("Rol USUARIO no encontrado"));
        usuario.setRol(rolUsuario);
        
        usuarioRepository.save(usuario);
        
        flash.addFlashAttribute("mensaje", "Registro exitoso. Ahora puedes iniciar sesión.");
        return "redirect:/login";
    }
}
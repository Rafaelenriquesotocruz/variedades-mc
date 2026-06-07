package com.variedadesmc.controller;

import com.variedadesmc.entity.Producto;
import com.variedadesmc.repository.CategoriaRepository;
import com.variedadesmc.repository.PersonalizacionRepository;
import com.variedadesmc.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private PersonalizacionRepository personalizacionRepository;
    
    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";
    

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("productos", productoRepository.findAll());
        model.addAttribute("titulo", "Todos los Productos");
        return "productos/lista";
    }
    

    @GetMapping("/categoria/{nombreCategoria}")
    public String filtrarPorCategoria(@PathVariable String nombreCategoria, Model model) {
        List<Producto> productosFiltrados = new ArrayList<>();
        
        for (Producto p : productoRepository.findAll()) {
            if (p.getCategoria() != null && p.getCategoria().getNombre().equalsIgnoreCase(nombreCategoria)) {
                productosFiltrados.add(p);
            }
        }
        
        model.addAttribute("productos", productosFiltrados);
        model.addAttribute("titulo", "Productos - " + nombreCategoria);
        return "productos/lista";
    }
    

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("personalizaciones", personalizacionRepository.findAll());
        model.addAttribute("titulo", "Nuevo Producto");
        model.addAttribute("accion", "Guardar Producto");
        return "productos/formulario";
    }
    

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto,
                          @RequestParam(value = "personalizacionIds", required = false) Long[] personalizacionIds,
                          @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
                          RedirectAttributes flash) {
        try {
            if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
                String nombreOriginal = imagenArchivo.getOriginalFilename();
                String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
                String nombreUnico = UUID.randomUUID().toString() + extension;
                
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                Path rutaImagen = Paths.get(UPLOAD_DIR + nombreUnico);
                Files.write(rutaImagen, imagenArchivo.getBytes());
                
                producto.setImagenUrl("/uploads/" + nombreUnico);
                producto.setImagenNombre(nombreOriginal);
            }
            
            if (personalizacionIds != null) {
                for (Long id : personalizacionIds) {
                    personalizacionRepository.findById(id).ifPresent(
                        p -> producto.getPersonalizaciones().add(p)
                    );
                }
            }
            
            productoRepository.save(producto);
            flash.addFlashAttribute("mensaje", "✅ Producto guardado correctamente");
        } catch (IOException e) {
            flash.addFlashAttribute("error", "❌ Error al guardar la imagen: " + e.getMessage());
        } catch (Exception e) {
            flash.addFlashAttribute("error", "❌ Error: " + e.getMessage());
        }
        return "redirect:/productos";
    }
    

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            flash.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/productos";
        }
        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("personalizaciones", personalizacionRepository.findAll());
        model.addAttribute("titulo", "Editar Producto");
        model.addAttribute("accion", "Actualizar Producto");
        return "productos/formulario";
    }
    

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            Producto producto = productoRepository.findById(id).orElse(null);
            if (producto != null && producto.getImagenUrl() != null) {
                String nombreImagen = producto.getImagenUrl().replace("/uploads/", "");
                Path rutaImagen = Paths.get(UPLOAD_DIR + nombreImagen);
                Files.deleteIfExists(rutaImagen);
            }
            productoRepository.deleteById(id);
            flash.addFlashAttribute("mensaje", " Producto eliminado correctamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", " No se puede eliminar, tiene pedidos asociados");
        }
        return "redirect:/productos";
    }
    

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes flash) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            flash.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/productos";
        }
        model.addAttribute("producto", producto);
        return "productos/ver";
    }
    

    @SuppressWarnings("unchecked")
    @PostMapping("/agregar-carrito/{id}")
    public String agregarAlCarrito(@PathVariable Long id, 
                                   @RequestParam(defaultValue = "1") int cantidad,
                                   HttpSession session,
                                   RedirectAttributes flash) {
        
        Producto producto = productoRepository.findById(id).orElse(null);
        
        if (producto == null) {
            flash.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/productos";
        }
        
        if (producto.getStock() < cantidad) {
            flash.addFlashAttribute("error", "No hay suficiente stock. Stock disponible: " + producto.getStock());
            return "redirect:/productos/ver/" + id;
        }
        

        Map<Long, Integer> carrito = (Map<Long, Integer>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new HashMap<>();
        }
        

        int nuevaCantidad = carrito.getOrDefault(id, 0) + cantidad;
        carrito.put(id, nuevaCantidad);
        session.setAttribute("carrito", carrito);
        
        flash.addFlashAttribute("mensaje", "✅ " + producto.getNombre() + " agregado al carrito (Cantidad: " + cantidad + ")");
        return "redirect:/productos/ver/" + id;
    }
}
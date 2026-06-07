package com.variedadesmc.controller;

import com.variedadesmc.entity.Categoria;
import com.variedadesmc.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;


    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("titulo", "Lista de Categorías");
        return "categorias/lista";
    }


    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoria", new Categoria());
        model.addAttribute("titulo", "Nueva Categoría");
        model.addAttribute("accion", "Guardar Categoría");
        return "categorias/formulario";
    }


    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes flash) {
        try {
            categoriaRepository.save(categoria);
            flash.addFlashAttribute("mensaje", "✅ Categoría guardada correctamente");
        } catch (Exception e) {
            flash.addFlashAttribute("mensaje", "❌ Error: " + e.getMessage());
        }
        return "redirect:/categorias";
    }


    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        Categoria categoria = categoriaRepository.findById(id).orElse(null);
        if (categoria == null) {
            flash.addFlashAttribute("mensaje", "Categoría no encontrada");
            return "redirect:/categorias";
        }
        model.addAttribute("categoria", categoria);
        model.addAttribute("titulo", "Editar Categoría");
        model.addAttribute("accion", "Actualizar Categoría");
        return "categorias/formulario";
    }


    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            categoriaRepository.deleteById(id);
            flash.addFlashAttribute("mensaje", "✅ Categoría eliminada correctamente");
        } catch (Exception e) {
            flash.addFlashAttribute("mensaje", "❌ No se puede eliminar, tiene productos asociados");
        }
        return "redirect:/categorias";
    }
}
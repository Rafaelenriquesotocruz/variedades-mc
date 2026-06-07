package com.variedadesmc.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "personalizaciones")
public class Personalizacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    private String tipo;
    private Double costoAdicional;
    private Boolean activo = true;
    
    @ManyToMany(mappedBy = "personalizaciones")
    private List<Producto> productos = new ArrayList<>();
    
    public Personalizacion() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Double getCostoAdicional() { return costoAdicional; }
    public void setCostoAdicional(Double costoAdicional) { this.costoAdicional = costoAdicional; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}

package MYV_CAKES.model;

// Importaciones para trabajar con la base de datos
import jakarta.persistence.*;
import java.math.BigDecimal;

// Esta clase representa los productos de la pastelería
@Entity
@Table(name = "productos")
public class Producto {

    // Identificador único de cada producto
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del producto
    @Column(nullable = false, length = 100)
    private String nombre;

    // Descripción del producto
    @Column(length = 500)
    private String descripcion;

    // Precio del producto
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // Ruta de la fotografía del producto
    private String imagen;

    // Categoría a la que pertenece
    @Column(nullable = false, length = 100)
    private String categoria;

    // Indica si el producto está disponible
    @Column(nullable = false)
    private boolean disponible = true;

    // Constructor vacío necesario para JPA
    public Producto() {
    }

    // Obtener el identificador
    public Long getId() {
        return id;
    }

    // Obtener el nombre
    public String getNombre() {
        return nombre;
    }

    // Asignar el nombre
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Obtener la descripción
    public String getDescripcion() {
        return descripcion;
    }

    // Asignar la descripción
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Obtener el precio
    public BigDecimal getPrecio() {
        return precio;
    }

    // Asignar el precio
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    // Obtener la imagen
    public String getImagen() {
        return imagen;
    }

    // Asignar la imagen
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    // Obtener la categoría
    public String getCategoria() {
        return categoria;
    }

    // Asignar la categoría
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    // Comprobar disponibilidad
    public boolean isDisponible() {
        return disponible;
    }

    // Cambiar disponibilidad
    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}

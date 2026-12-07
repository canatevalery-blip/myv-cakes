
package MYV_CAKES.controller;

// Importaciones del proyecto
import MYV_CAKES.model.Producto;
import MYV_CAKES.service.ProductoService;

// Importaciones de Spring
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

// Controlador principal de la tienda
@Controller
public class InicioController {

    private final ProductoService productoService;

    // Conectar el controlador con el servicio
    public InicioController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // Mostrar la página principal
    @GetMapping("/")
    public String inicio(Model model) {

        // Obtener los productos registrados
        List<Producto> productos = productoService.listarProductos();

        // Enviar los productos a la página HTML
        model.addAttribute("productos", productos);

        return "index";
    }
}

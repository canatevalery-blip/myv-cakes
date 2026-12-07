
package MYV_CAKES.controller;

import MYV_CAKES.model.DetallePedido;
import MYV_CAKES.model.Producto;
import MYV_CAKES.service.ProductoService;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final ProductoService productoService;

    public CarritoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    private List<DetallePedido> obtenerCarrito(HttpSession session) {

        List<DetallePedido> carrito =
                (List<DetallePedido>) session.getAttribute("carrito");

        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute("carrito", carrito);
        }

        return carrito;
    }

    @GetMapping
    public String mostrarCarrito(HttpSession session, Model model) {

        List<DetallePedido> detalles = obtenerCarrito(session);

        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }

        model.addAttribute("detalles", detalles);
        model.addAttribute("total", total);

        return "carrito";
    }

    @PostMapping("/agregar/{id}")
    public String agregarProducto(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer cantidad,
            HttpSession session) {

        if (cantidad == null || cantidad < 1) {
            return "redirect:/";
        }

        Producto producto = productoService.buscarProducto(id).orElse(null);

        if (producto == null || !producto.isDisponible()) {
            return "redirect:/";
        }

        List<DetallePedido> carrito = obtenerCarrito(session);

        boolean encontrado = false;

        for (DetallePedido detalle : carrito) {

            if (detalle.getProductoId().equals(id)) {

                detalle.setCantidad(detalle.getCantidad() + cantidad);

                detalle.setSubtotal(
                        detalle.getPrecioUnitario().multiply(
                                BigDecimal.valueOf(detalle.getCantidad())
                        )
                );

                encontrado = true;
                break;
            }
        }

        if (!encontrado) {

            DetallePedido detalle = new DetallePedido();

            detalle.setProductoId(producto.getId());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(cantidad);

            detalle.setSubtotal(
                    producto.getPrecio().multiply(BigDecimal.valueOf(cantidad))
            );

            carrito.add(detalle);
        }

        return "redirect:/carrito";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarCantidad(
            @PathVariable Long id,
            @RequestParam Integer cantidad,
            HttpSession session) {

        List<DetallePedido> carrito = obtenerCarrito(session);

        for (DetallePedido detalle : carrito) {

            if (detalle.getProductoId().equals(id)) {

                if (cantidad == null || cantidad <= 0) {
                    carrito.remove(detalle);
                } else {
                    detalle.setCantidad(cantidad);

                    detalle.setSubtotal(
                            detalle.getPrecioUnitario().multiply(
                                    BigDecimal.valueOf(cantidad)
                            )
                    );
                }

                break;
            }
        }

        return "redirect:/carrito";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(
            @PathVariable Long id,
            HttpSession session) {

        List<DetallePedido> carrito = obtenerCarrito(session);

        carrito.removeIf(
                detalle -> detalle.getProductoId().equals(id)
        );

        return "redirect:/carrito";
    }

}

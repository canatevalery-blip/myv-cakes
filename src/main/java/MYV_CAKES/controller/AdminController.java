
package MYV_CAKES.controller;

import MYV_CAKES.service.ProductoService;
import MYV_CAKES.service.PedidoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final ProductoService productoService;
    private final PedidoService pedidoService;

    public AdminController(
            ProductoService productoService,
            PedidoService pedidoService) {

        this.productoService = productoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/admin")
    public String mostrarPanel(Model model) {

        model.addAttribute(
                "totalProductos",
                productoService.listarProductos().size()
        );

        model.addAttribute(
                "totalPedidos",
                pedidoService.listarPedidos().size()
        );

        model.addAttribute(
                "pedidosPendientes",
                pedidoService.listarPedidos()
                        .stream()
                        .filter(p -> "PENDIENTE".equals(p.getEstado()))
                        .count()
        );

        return "admin";
    }
}

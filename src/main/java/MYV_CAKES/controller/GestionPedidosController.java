
package MYV_CAKES.controller;

import MYV_CAKES.model.Pedido;
import MYV_CAKES.repository.PedidoRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/gestionar-pedidos")
public class GestionPedidosController {

    private final PedidoRepository pedidoRepository;

    public GestionPedidosController(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    // Mostrar todos los pedidos
    @GetMapping
    public String mostrarPedidos(Model model) {
        model.addAttribute("pedidos", pedidoRepository.findAll());
        return "gestionar-pedidos";
    }

    // Actualizar el estado de un pedido
    @PostMapping("/estado/{id}")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {

        Pedido pedido = pedidoRepository.findById(id).orElse(null);

        if (pedido != null &&
                (estado.equals("PENDIENTE")
                || estado.equals("CONFIRMADO")
                || estado.equals("EN_PREPARACION")
                || estado.equals("LISTO")
                || estado.equals("ENTREGADO")
                || estado.equals("CANCELADO"))) {

            pedido.setEstado(estado);
            pedidoRepository.save(pedido);
        }

        return "redirect:/admin/gestionar-pedidos";
    }
}

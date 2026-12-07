
package MYV_CAKES.controller;

import MYV_CAKES.model.DetallePedido;
import MYV_CAKES.model.Pedido;
import MYV_CAKES.model.Producto;
import MYV_CAKES.service.PedidoService;
import MYV_CAKES.service.ProductoService;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;

    public PedidoController(PedidoService pedidoService,
                            ProductoService productoService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
    }

    @PostMapping("/crear")
    @ResponseBody
    public ResponseEntity<?> crearPedido(
            @RequestBody PedidoSolicitud solicitud) {

        try {
            if (solicitud.nombre() == null || solicitud.nombre().isBlank()
                    || solicitud.telefono() == null || solicitud.telefono().isBlank()
                    || solicitud.fecha() == null
                    || solicitud.productos() == null
                    || solicitud.productos().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Completa los datos del pedido."));
            }

            if (!solicitud.fecha().isAfter(LocalDate.now().minusDays(1))) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La fecha del pedido no es válida."));
            }

            if (!"Domicilio".equals(solicitud.entrega())
                    && !"Recoger en el local".equals(solicitud.entrega())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Tipo de entrega no válido."));
            }

            if ("Domicilio".equals(solicitud.entrega())
                    && (solicitud.direccion() == null
                    || solicitud.direccion().isBlank())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Debes indicar la dirección."));
            }

            Pedido pedido = new Pedido();
            pedido.setNombreCliente(solicitud.nombre().trim());
            pedido.setTelefono(solicitud.telefono().trim());
            pedido.setTipoEntrega(solicitud.entrega());
            pedido.setDireccion(solicitud.direccion());
            pedido.setFechaEntrega(solicitud.fecha());
            pedido.setMetodoPago(solicitud.metodoPago());
            pedido.setNotas(solicitud.notas());

            BigDecimal total = BigDecimal.ZERO;

            for (ProductoSolicitado item : solicitud.productos()) {

                if (item.id() == null || item.cantidad() == null
                        || item.cantidad() < 1 || item.cantidad() > 100) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Hay un producto o cantidad inválida."));
                }

                Producto producto = productoService
                        .buscarProducto(item.id()).orElse(null);

                if (producto == null || !producto.isDisponible()) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Uno de los productos ya no está disponible."));
                }

                BigDecimal subtotal = producto.getPrecio()
                        .multiply(BigDecimal.valueOf(item.cantidad()));

                DetallePedido detalle = new DetallePedido();
                detalle.setProductoId(producto.getId());
                detalle.setNombreProducto(producto.getNombre());
                detalle.setPrecioUnitario(producto.getPrecio());
                detalle.setCantidad(item.cantidad());
                detalle.setSubtotal(subtotal);

                pedido.agregarDetalle(detalle);
                total = total.add(subtotal);
            }

            pedido.setTotal(total);

            Pedido pedidoGuardado = pedidoService.guardarPedido(pedido);

            return ResponseEntity.ok(Map.of(
                    "id", pedidoGuardado.getId(),
                    "total", total.toPlainString()
            ));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "No se pudo registrar el pedido."));
        }
    }

    public record PedidoSolicitud(
            String nombre,
            String telefono,
            String entrega,
            String direccion,
            LocalDate fecha,
            String metodoPago,
            String notas,
            List<ProductoSolicitado> productos
    ) {}

    public record ProductoSolicitado(
            Long id,
            Integer cantidad
    ) {}
}

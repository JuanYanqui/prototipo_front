package com.comercialnova.front.api;

import com.comercialnova.front.modelo.MovimientoInventario;
import com.comercialnova.front.modelo.Producto;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ProductoApi {

    private final RestCliente cliente;

    public ProductoApi(RestCliente cliente) {
        this.cliente = cliente;
    }

    public List<Producto> listar() {
        return cliente.llamar(() -> Arrays.asList(cliente.rest().getForObject("/api/productos", Producto[].class)));
    }

    public Producto obtener(Long id) {
        return cliente.llamar(() -> cliente.rest().getForObject("/api/productos/{id}", Producto.class, id));
    }

    public MovimientoInventario mover(Long id, String tipo, int cantidad, String motivo, Long version) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("tipo", tipo);
        cuerpo.put("cantidad", cantidad);
        cuerpo.put("motivo", motivo);
        cuerpo.put("version", version);
        return cliente.llamar(() -> cliente.rest().postForObject(
                "/api/productos/{id}/movimientos", cuerpo, MovimientoInventario.class, id));
    }

    public List<MovimientoInventario> movimientos(Long id) {
        return cliente.llamar(() -> Arrays.asList(cliente.rest().getForObject(
                "/api/productos/{id}/movimientos", MovimientoInventario[].class, id)));
    }
}

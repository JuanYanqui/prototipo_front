package com.comercialnova.front.beans.inventario;

import com.comercialnova.front.api.ApiException;
import com.comercialnova.front.api.ProductoApi;
import com.comercialnova.front.core.CtrTemplate;
import com.comercialnova.front.modelo.MovimientoInventario;
import com.comercialnova.front.modelo.Producto;
import java.util.Collections;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import org.primefaces.PrimeFaces;
import org.springframework.stereotype.Component;

@Component("CtrInventarioProductos")
@ViewScoped
public class CtrInventarioProductos extends CtrTemplate {

    private final transient ProductoApi productoApi;

    private List<Producto> productos = Collections.emptyList();

    private Producto productoMovimiento;
    private String tipoMovimiento = "ENTRADA";
    private Integer cantidadMovimiento = 1;
    private String motivoMovimiento;

    public CtrInventarioProductos(ProductoApi productoApi) {
        super("Inventario de productos");
        this.productoApi = productoApi;
    }

    @PostConstruct
    public void init() {
        filtrar();
    }

    public void filtrar() {
        try {
            productos = productoApi.listar();
        } catch (ApiException e) {
            msgError(e.getMessage());
        }
    }

    public void prepararMovimiento(Producto p) {
        productoMovimiento = p;
        tipoMovimiento = "ENTRADA";
        cantidadMovimiento = 1;
        motivoMovimiento = null;
    }

    public void registrarMovimiento() {
        if (productoMovimiento == null || cantidadMovimiento == null || cantidadMovimiento <= 0) {
            msgWarning("Indique una cantidad mayor a cero");
            return;
        }
        try {
            MovimientoInventario m = productoApi.mover(productoMovimiento.getId(), tipoMovimiento,
                    cantidadMovimiento, motivoMovimiento, productoMovimiento.getVersion());
            msgInfo(("SALIDA".equals(tipoMovimiento) ? "Salida" : "Entrada") + " registrada: "
                    + productoMovimiento.getNombre() + " pasa de " + m.getStockAnterior() + " a "
                    + m.getStockNuevo() + " unidades");
            PrimeFaces.current().ajax().addCallbackParam("guardado", true);
            filtrar();
        } catch (ApiException e) {
            msgError(e.getMessage());
        }
    }

    public long getTotalBajoMinimo() {
        return productos.stream().filter(Producto::isBajoMinimo).count();
    }

    public List<Producto> getProductos() { return productos; }
    public Producto getProductoMovimiento() { return productoMovimiento; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public Integer getCantidadMovimiento() { return cantidadMovimiento; }
    public void setCantidadMovimiento(Integer cantidadMovimiento) { this.cantidadMovimiento = cantidadMovimiento; }
    public String getMotivoMovimiento() { return motivoMovimiento; }
    public void setMotivoMovimiento(String motivoMovimiento) { this.motivoMovimiento = motivoMovimiento; }
}

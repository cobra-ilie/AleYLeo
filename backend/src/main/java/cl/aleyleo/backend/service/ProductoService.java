package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.ProductoRequest;
import cl.aleyleo.backend.dto.ProductoResponse;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.exception.RecursoNoEncontradoException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.repository.CarroItemRepository;
import cl.aleyleo.backend.repository.FavoritoRepository;
import cl.aleyleo.backend.repository.PedidoDetalleRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final FavoritoRepository favoritoRepository;
    private final CarroItemRepository carroItemRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final ActividadService actividadService;
    private final String carpetaImagenes;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService,
                           FavoritoRepository favoritoRepository, CarroItemRepository carroItemRepository,
                           PedidoDetalleRepository pedidoDetalleRepository, ActividadService actividadService,
                           @Value("${app.carpeta-imagenes}") String carpetaImagenes) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.favoritoRepository = favoritoRepository;
        this.carroItemRepository = carroItemRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.actividadService = actividadService;
        this.carpetaImagenes = carpetaImagenes;
    }

    // Lista todo, o filtra por categoría, o busca por nombre.
    public List<ProductoResponse> listar(Long categoriaId, String texto) {
        List<Producto> lista;
        if (categoriaId != null) lista = productoRepository.findByCategoriaIdOrderByNombre(categoriaId);
        else if (texto != null && !texto.isBlank()) lista = productoRepository.findByNombreContainingIgnoreCaseOrderByNombre(texto.trim());
        else lista = productoRepository.findAll(Sort.by("nombre"));
        return lista.stream().map(ProductoResponse::desde).toList();
    }

    public Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    public ProductoResponse crear(String correo, ProductoRequest req) {
        Producto p = new Producto();
        copiarDatos(req, p);
        productoRepository.save(p);
        actividadService.registrar(correo, Accion.CREAR_PRODUCTO, p.getNombre() + " (stock " + p.getStock() + ")");
        return ProductoResponse.desde(p);
    }

    public ProductoResponse actualizar(String correo, Long id, ProductoRequest req) {
        Producto p = buscar(id);
        copiarDatos(req, p);
        productoRepository.save(p);
        actividadService.registrar(correo, Accion.EDITAR_PRODUCTO, p.getNombre() + " (precio " + p.getPrecio() + ", stock " + p.getStock() + ")");
        return ProductoResponse.desde(p);
    }

    // Al eliminar se saca de favoritos y carros. Si ya se vendió, no se puede eliminar.
    @Transactional
    public void eliminar(String correo, Long id) {
        Producto p = buscar(id);
        if (pedidoDetalleRepository.existsByProductoId(id)) {
            throw new NegocioException("No se puede eliminar: el producto tiene pedidos. Deja su stock en 0.");
        }
        favoritoRepository.deleteByProductoId(id);
        carroItemRepository.deleteByProductoId(id);
        productoRepository.delete(p);
        actividadService.registrar(correo, Accion.ELIMINAR_PRODUCTO, p.getNombre());
    }

    // Guarda la foto en la carpeta uploads y deja su ruta en el producto: /uploads/producto_5_123.jpg
    public ProductoResponse subirImagen(String correo, Long id, MultipartFile archivo) {
        Producto p = buscar(id);
        if (archivo == null || archivo.isEmpty()) {
            throw new NegocioException("No se recibió ninguna imagen");
        }
        try {
            Path carpeta = Path.of(carpetaImagenes).toAbsolutePath();
            Files.createDirectories(carpeta);
            String nombre = "producto_" + id + "_" + System.currentTimeMillis() + ".jpg";
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            p.setImagen("/uploads/" + nombre);
            productoRepository.save(p);
        } catch (IOException e) {
            throw new NegocioException("No se pudo guardar la imagen: " + e.getMessage());
        }
        actividadService.registrar(correo, Accion.SUBIR_FOTO_PRODUCTO, p.getNombre());
        return ProductoResponse.desde(p);
    }

    private void copiarDatos(ProductoRequest req, Producto p) {
        Categoria categoria = categoriaService.obtener(req.categoriaId());
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion().trim());
        p.setMaterial(req.material().trim());
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        // Si la app no manda imagen, se mantiene la que tenía
        if (req.imagen() != null && !req.imagen().isBlank()) p.setImagen(req.imagen());
        else if (p.getImagen() == null) p.setImagen(categoria.getImagen());
        p.setCategoria(categoria);
    }
}

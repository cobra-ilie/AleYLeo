package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.CategoriaRequest;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.exception.RecursoNoEncontradoException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.repository.CategoriaRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final ActividadService actividadService;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                            ActividadService actividadService) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.actividadService = actividadService;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll(Sort.by("nombre"));
    }

    public Categoria obtener(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no existe"));
    }

    public Categoria crear(String correo, CategoriaRequest req) {
        if (categoriaRepository.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new NegocioException("Ya existe una categoría con ese nombre");
        }
        Categoria c = categoriaRepository.save(new Categoria(req.nombre().trim(), req.descripcion(), req.imagen()));
        actividadService.registrar(correo, Accion.CREAR_CATEGORIA, c.getNombre());
        return c;
    }

    public Categoria actualizar(String correo, Long id, CategoriaRequest req) {
        Categoria c = obtener(id);
        c.setNombre(req.nombre().trim());
        c.setDescripcion(req.descripcion());
        c.setImagen(req.imagen());
        categoriaRepository.save(c);
        actividadService.registrar(correo, Accion.EDITAR_CATEGORIA, c.getNombre());
        return c;
    }

    // No se elimina si tiene productos asociados.
    public void eliminar(String correo, Long id) {
        Categoria c = obtener(id);
        if (productoRepository.countByCategoriaId(id) > 0) {
            throw new NegocioException("No se puede eliminar: la categoría tiene productos");
        }
        categoriaRepository.delete(c);
        actividadService.registrar(correo, Accion.ELIMINAR_CATEGORIA, c.getNombre());
    }
}

package cl.aleyleo.backend.config;

import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.model.Rol;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.CategoriaRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// Carga datos ficticios al iniciar, solo si la base está vacía.
// Cuentas: admin@aleyleo.cl / admin123 (propietaria) y cliente@aleyleo.cl / cliente123 (cliente).
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Alejandra Propietaria", "admin@aleyleo.cl",
                    passwordEncoder.encode("admin123"), "911111111", "Taller Ale y Leo, Santiago", Rol.ADMIN));
            usuarioRepository.save(new Usuario("Cliente Demo", "cliente@aleyleo.cl",
                    passwordEncoder.encode("cliente123"), "922222222", "Av. España 8, Santiago Centro", Rol.CLIENTE));
        }
        if (categoriaRepository.count() == 0) {
            Categoria ceramica = categoria("Cerámica y greda", "Piezas modeladas a mano y cocidas en horno", "img_ceramica");
            Categoria textil = categoria("Textiles", "Tejidos en telar y a palillo con lana natural", "img_textil");
            Categoria madera = categoria("Madera", "Utensilios y decoración tallados en madera nativa", "img_madera");
            Categoria joyeria = categoria("Joyería", "Aros, collares y anillos de plata y cobre", "img_joyeria");
            Categoria cesteria = categoria("Cestería", "Canastos y paneras de fibras vegetales", "img_cesteria");
            Categoria cuero = categoria("Cuero", "Bolsos y accesorios cosidos a mano", "img_cuero");

            productoRepository.saveAll(List.of(
                    producto("Vasija de greda Pomaire", "Vasija tradicional para servir o decorar.", "Greda cocida y pulida a mano", 18990, 8, ceramica),
                    producto("Set de 4 tazones", "Tazones esmaltados en tono terracota.", "Cerámica esmaltada", 24990, 5, ceramica),
                    producto("Chanchito de la suerte", "Clásica figura de greda de tres patas.", "Greda negra de Quinchamalí", 7990, 15, ceramica),
                    producto("Manta de telar", "Manta de lana de oveja teñida con tintes naturales.", "Telar mapuche, lana natural", 45990, 3, textil),
                    producto("Bufanda a palillo", "Bufanda suave y abrigada en tonos tierra.", "Lana de alpaca a palillo", 15990, 10, textil),
                    producto("Camino de mesa", "Camino de mesa con diseño de grecas.", "Telar de cintura, algodón", 12990, 0, textil),
                    producto("Tabla para picoteo", "Tabla grande para quesos y fiambres.", "Madera de raulí tallada", 21990, 6, madera),
                    producto("Set de cucharas", "Tres cucharas de cocina de distintos tamaños.", "Madera de olivo pulida", 9990, 12, madera),
                    producto("Mate de palo santo", "Mate tallado con bombilla de alpaca.", "Palo santo y alpaca", 13990, 7, madera),
                    producto("Aros de plata con lapislázuli", "Aros colgantes con piedra nacional.", "Plata 950 y lapislázuli", 29990, 4, joyeria),
                    producto("Collar de cobre", "Collar martillado a mano.", "Cobre chileno martillado", 16990, 9, joyeria),
                    producto("Anillo trenzado", "Anillo de alambre de plata trenzado.", "Plata 950", 11990, 14, joyeria),
                    producto("Panera de mimbre", "Panera ovalada con tapa.", "Mimbre de Chimbarongo", 10990, 10, cesteria),
                    producto("Canasto de coirón", "Canasto decorativo con tejido en espiral.", "Fibra de coirón", 19990, 5, cesteria),
                    producto("Individuales de totora", "Set de 4 individuales para la mesa.", "Totora tejida", 8990, 20, cesteria),
                    producto("Bolso de cuero", "Bolso cruzado con costura a mano.", "Cuero de vacuno curtido vegetal", 49990, 2, cuero),
                    producto("Billetera artesanal", "Billetera con grabado de copihue.", "Cuero repujado", 14990, 11, cuero),
                    producto("Llavero de cuero", "Llavero con iniciales grabadas.", "Cuero de vacuno", 3990, 30, cuero)
            ));
        }
    }

    private Categoria categoria(String nombre, String descripcion, String imagen) {
        return categoriaRepository.save(new Categoria(nombre, descripcion, imagen));
    }

    private Producto producto(String nombre, String descripcion, String material, int precio, int stock, Categoria c) {
        return new Producto(nombre, descripcion, material, precio, stock, c.getImagen(), c);
    }
}

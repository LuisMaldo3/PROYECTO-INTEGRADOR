package pe.tecsup.vynk.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pe.tecsup.vynk.model.PreferenciasUsuario;

public interface PreferenciasUsuarioRepository extends MongoRepository<PreferenciasUsuario, String> {
}

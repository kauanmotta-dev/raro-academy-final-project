package br.com.raroacademy.rarohardwares.controller.user;

import br.com.raroacademy.rarohardwares.domain.user.entity.User;
import br.com.raroacademy.rarohardwares.repository.user.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("usuario")
public class UserController {

    @Autowired
    UsuarioRepository usuarioRepository;

    @GetMapping
    public List<User> listAll(){
        return usuarioRepository.findAll();
    }

    @PostMapping
    public User save(@RequestBody User usuario){
        return usuarioRepository.save(usuario);
    }

}

package marco.ecom.controllers;

import marco.ecom.dto.user.CreateUserRequest;
import marco.ecom.dto.user.CreateUserResonse;
import marco.ecom.dto.user.LoginRequest;
import marco.ecom.dto.user.LoginResponse;
import marco.ecom.models.User;
import marco.ecom.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    // GET - OBTENER
    // POST - CREAR
    // PUT - ACTUALIZAR
    // DELETE - ELIMINAR

    @PostMapping
    public ResponseEntity<CreateUserResonse> create(@RequestBody CreateUserRequest request) {
        CreateUserResonse user = userService.create(request);
        return ResponseEntity.ok(user);
    }
    @GetMapping(value = "/{id}")
    public ResponseEntity<?>  findById(@PathVariable Long id) {
        try {
            CreateUserResonse response = userService.findById(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "message", e.getMessage(),
                    "statusCode", HttpStatus.NOT_FOUND.value()
            ));
        }
    }
}

package marco.ecom.services;


import marco.ecom.dto.role.RoleDTO;
import marco.ecom.dto.user.CreateUserRequest;
import marco.ecom.dto.user.CreateUserResonse;
import marco.ecom.dto.user.LoginRequest;
import marco.ecom.dto.user.LoginResponse;
import marco.ecom.models.Role;
import marco.ecom.models.User;
import marco.ecom.models.UserHasRoles;
import marco.ecom.repositories.RoleRepository;
import marco.ecom.repositories.UserHasRolesRepository;
import marco.ecom.repositories.UserRepository;
import marco.ecom.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserHasRolesRepository userHasRolesRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public CreateUserResonse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email)) {
            throw new RuntimeException("El correo ya esta registrado");
        }
        User user = new User();
        user.setName(request.name);
        user.setLastname(request.lastname);
        user.setPhone(request.phone);
        user.setEmail(request.email);
        String encryptedPassword = passwordEncoder.encode(request.password);
        user.setPassword(encryptedPassword);

        User savedUser = userRepository.save(user);
        Role clientRole = roleRepository.findById("CLIENT").orElseThrow(
                () -> new RuntimeException("El rol de cliente no existe")
        );

        UserHasRoles userHasRoles = new UserHasRoles(savedUser, clientRole);
        userHasRolesRepository.save(userHasRoles);

        CreateUserResonse resonse = new CreateUserResonse();
        resonse.setId(savedUser.getId());
        resonse.setName(savedUser.getName());
        resonse.setLastname(savedUser.getLastname());
        resonse.setPhone(savedUser.getPhone());
        resonse.setEmail(savedUser.getEmail());
        resonse.setImage(savedUser.getImage());

        List<Role> roles = roleRepository.findAllByUserHasRoles_User_Id(savedUser.getId());

        List<RoleDTO> roleDTOS = roles.stream().
                map(role -> new RoleDTO(role.getId(), role.getName(),
                role.getImage(), role.getRoute())).toList();

        resonse.setRoles(roleDTOS);

        return resonse;
    }
    @Transactional
    public LoginResponse  login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail()).
                orElseThrow(() -> new RuntimeException("El email o contraseña no son validos"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new RuntimeException("El email o password no son validos");
        }

        String token = jwtUtil.generateToken(user);
        List<Role> roles = roleRepository.findAllByUserHasRoles_User_Id(user.getId());
        List<RoleDTO> roleDTOS = roles.stream().
                map(role -> new RoleDTO(role.getId(), role.getName(),
                        role.getImage(), role.getRoute())).toList();

        CreateUserResonse createUserResonse = new CreateUserResonse();
        createUserResonse.setId(user.getId());
        createUserResonse.setName(user.getName());
        createUserResonse.setLastname(user.getLastname());
        createUserResonse.setPhone(user.getPhone());
        createUserResonse.setEmail(user.getEmail());
        createUserResonse.setImage(user.getImage());
        createUserResonse.setRoles(roleDTOS);

        LoginResponse response = new LoginResponse();
        response.setToken("Baerer "+ token);
        response.setUser(createUserResonse);

        return response;
    }
    @Transactional
    public CreateUserResonse  findById(long id) {

        User user = userRepository.findById(id).
                orElseThrow(() -> new RuntimeException("El email o contraseña no son validos"));

        List<Role> roles = roleRepository.findAllByUserHasRoles_User_Id(user.getId());

        List<RoleDTO> roleDTOS = roles.stream().
                map(role -> new RoleDTO(role.getId(), role.getName(),
                        role.getImage(), role.getRoute())).toList();

        CreateUserResonse createUserResonse = new CreateUserResonse();
        createUserResonse.setId(user.getId());
        createUserResonse.setName(user.getName());
        createUserResonse.setLastname(user.getLastname());
        createUserResonse.setPhone(user.getPhone());
        createUserResonse.setEmail(user.getEmail());
        createUserResonse.setImage(user.getImage());
        createUserResonse.setRoles(roleDTOS);

        return createUserResonse;
    }

}

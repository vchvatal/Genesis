package cz.engeto.genesis.controller;

import cz.engeto.genesis.dto.UserCreateDto;
import cz.engeto.genesis.dto.UserShortDto;
import cz.engeto.genesis.model.User;
import cz.engeto.genesis.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Zalozeni noveho uzivatele: POST api/v1/users
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody UserCreateDto userDto) {
        User newUser = userService.saveUser(userDto);
        return new ResponseEntity<>(newUser, HttpStatus.CREATED);
    }

    // 2. Informace o uzivateli: GET api/v1/users/{id} (?detail=true)
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id, @RequestParam(defaultValue = "false") boolean detail) {
        User user = userService.getUserById(id);

        if (detail) {
            // Cela entita User (vcetne personId a uuid)
            return ResponseEntity.ok(user);
        } else {
            // Pouze zkracene DTO
            UserShortDto shortDto = new UserShortDto(user.getId(), user.getName(), user.getSurname());
            return ResponseEntity.ok(shortDto);
        }
    }

    // 3. Informace o vsech uzivatelich: GET api/v1/users (?detail=true)
    @GetMapping
    public ResponseEntity<List<?>> getAllUsers(@RequestParam(defaultValue = "false") boolean detail) {
        if (detail) {
            // Cele entity User (vcetne personId a uuid)
            return ResponseEntity.ok(userService.getAllUsersDetailed());
        } else {
            // Pouze zkracene DTO (UserShortDTO)
            return ResponseEntity.ok(userService.getAllUsersBasic());
        }
    }

    // 4. Upraveni informace o uzivateli: PUT api/v1/users
    @PutMapping
    public ResponseEntity<User> updateUser(@Valid @RequestBody UserShortDto userDto) {
        User newUser = userService.updateUser(userDto);
        return ResponseEntity.ok(newUser);
    }

    // 5. Smazani uzivatele: DELETE api/v1/users/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
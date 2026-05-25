package cz.engeto.genesis.service;


import cz.engeto.genesis.dto.UserCreateDto;
import cz.engeto.genesis.dto.UserShortDto;
import cz.engeto.genesis.model.User;
import cz.engeto.genesis.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final List<String> allowedPersonIds; // Seznam povolenych uzivatelu
    private final String FILE_PATH = "dataPersonId.txt";

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.allowedPersonIds = loadPersonIdsFromFile(); // Nacteni povolenych uzivatelu ze souboru
    }

    // 1. Vytvoreni noveho uzivatele
    @Transactional
    public User saveUser(UserCreateDto userDto) {
        // Kontrola povoleného ID, hledáme v seznamu v paměti
        if (!allowedPersonIds.contains(userDto.getPersonId())) {
            throw new RuntimeException("Chyba: ID " + userDto.getPersonId() + " nepovolený uživatel.");
        }

        // Kontrola duplicity v DB
        if (userRepository.existsByPersonId(userDto.getPersonId())) {
            throw new RuntimeException("Chyba: ID " + userDto.getPersonId() + " již existuje.");
        }

        User user = new User();
        user.setName(userDto.getName());
        user.setSurname(userDto.getSurname());
        user.setPersonId(userDto.getPersonId());
        user.setUuid(UUID.randomUUID().toString());

        return userRepository.save(user);
    }

    // 2. Update dat (PUT)
    @Transactional
    public User updateUser(UserShortDto userDto) {
        User user = userRepository.findById(userDto.getId())
                .orElseThrow(() -> new RuntimeException("Chyba: Uživatel s ID " + userDto.getId() + " neexistuje."));

        user.setName(userDto.getName());
        user.setSurname(userDto.getSurname());

        return userRepository.save(user);
    }

    // 3. Metoda pro nacteni souboru
    private List<String> loadPersonIdsFromFile() {
        try {
            ClassPathResource resource = new ClassPathResource(FILE_PATH);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

                return reader.lines()
                        .map(String::trim)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            // V pripade chyby pri nacitani souboru se aplikace ukonci
            throw new IllegalStateException("Chyba: Nepodařilo se načíst seznam povolených uživatelů.");
        }
    }

    // 4. Informace o vsech uzivatelich rozsirene
    public List<User> getAllUsersDetailed() {
        return userRepository.findAll();
    }


    // 5. Informace o vsech uzivatelich zkracene
    public List<UserShortDto> getAllUsersBasic() {
        List<User> users = userRepository.findAll();
        List<UserShortDto> shortUsers = new ArrayList<>();
        for (User user : users) {
            shortUsers.add(new UserShortDto(user.getId(), user.getName(), user.getSurname()));
        }
        return shortUsers;
    }

    // 6. Informace o jednom uzivateli podle ID
    public User getUserById(int id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            return optionalUser.get();
        } else {
            throw new RuntimeException("Chyba: Uživatel s ID " + id + " neexistuje.");
        }
    }

    // 7. Smazani uzivatele
    public void deleteUser(int id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("Chyba : Nelze smazat, uživatel s ID " + id + " neexistuje.");
        }
    }
}

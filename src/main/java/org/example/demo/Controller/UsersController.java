package org.example.demo.Controller;

import org.example.demo.Model.Users;
import org.example.demo.Service.ImageUtils;
import org.example.demo.Service.RoleRepository;
import org.example.demo.Service.UsersMapper;
import org.example.demo.Service.UsersRepository;
import org.example.demo.dto.UsersDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.example.demo.security.CustomUserDetails;
import org.example.demo.security.jwt.JwtUtils;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UsersController {
    private UsersRepository usersRepository;
    private UsersMapper userMapper;
    private RoleRepository roleRepository;
    private AuthenticationManager authenticationManager;
    private JwtUtils jwtUtils;
    @Autowired
    public UsersController(UsersRepository usersRepository, UsersMapper userMapper, RoleRepository roleRepository,AuthenticationManager authenticationManager,JwtUtils jwtUtils) {
        this.usersRepository = usersRepository;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
        this.authenticationManager=authenticationManager;
        this.jwtUtils=jwtUtils;
    }

    //V
    @GetMapping("/getUser/{id}")
    @PreAuthorize("hesRole('ROLE_ADMIN')")
    public ResponseEntity<UsersDTO> getUser(@PathVariable long id) throws IOException {
        Users user = usersRepository.findById(id).orElse(null);
        if (user != null)
            return new ResponseEntity<>(userMapper.userToDTO(user), HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    //?
    @GetMapping("/getAllUsers")
    public ResponseEntity<List<UsersDTO>> getAllUsers() {
        try {
            List<Users> users = usersRepository.findAll();
            return new ResponseEntity<>(userMapper.usersToDTO(users), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    //V
//    @PostMapping("/uploadUser")
    @PostMapping("/signUp")
    public ResponseEntity<Users> uploadUser(@RequestPart("image") MultipartFile file, Users user) throws IOException {
        try {
            if (usersRepository.existsUsersByEmail(user.getEmail())) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            //הצפנה
            String pass = user.getPassword();
            user.setPassword(new BCryptPasswordEncoder(8).encode(pass));

            user.getRoles().add(roleRepository.findById((long) 1).get());
            ImageUtils.uploadImage(file);
            user.setImagePath(file.getOriginalFilename());
            Users u = usersRepository.save(user);
            return new ResponseEntity<>(u, HttpStatus.CREATED);
        } catch (IOException e) {
            System.out.println(e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //הוספתי פונקצית התחברות
//    @PostMapping("/signIn")
//    public ResponseEntity signIn(@RequestBody Users user) {
//        try {
//            if (usersRepository.existsUsersByEMail(user.geteMail())) {
//                Users u = usersRepository.getUsersByEMail(user.geteMail());
//                if (u.getPassword().equals(user.getPassword())) {
//                    return new ResponseEntity<>(u.getId(), HttpStatus.OK);
//                }
//                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//            }
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (Exception e) {
//            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }

        @PostMapping("/signIn")
    public ResponseEntity signIn(@RequestBody Users user) {
          try {
              Authentication authentication=authenticationManager
                      .authenticate(new UsernamePasswordAuthenticationToken(user.getUserName(),user.getPassword()));

              SecurityContextHolder.getContext().setAuthentication(authentication);
              CustomUserDetails userDetails=(CustomUserDetails)authentication.getPrincipal();

              ResponseCookie jwtCookie=jwtUtils.generateJwtCookie(userDetails);

              return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,jwtCookie.toString())
                      .body(userDetails.getUsername());

          }
          catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        }

    @PostMapping("/signOut")
    public ResponseEntity signOut() {
        try {
            // 1. יצירת עוגייה שתבטל את ה-JWT Cookie הקיימת (הגדרת MaxAge ל-0)
            // ההנחה היא שהמתודה generateNullJwtCookie קיימת ב-jwtUtils
            ResponseCookie nullCookie = jwtUtils.generateNullJwtCookie();

            // 2. ניקוי ה-Security Context (לא תמיד נחוץ, אך מומלץ)
            SecurityContextHolder.clearContext();

            // 3. החזרת תגובה עם העוגייה המבוטלת
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, nullCookie.toString())
                    .body("You've been signed out successfully.");

        } catch (Exception e) {
            // טיפול בשגיאות (למרות שב-Logout זה נדיר)
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}


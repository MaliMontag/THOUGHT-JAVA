package org.example.demo.Controller;

import jakarta.validation.Valid;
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
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.example.demo.security.CustomUserDetails;
import org.example.demo.security.jwt.JwtUtils;
import org.example.demo.Service.EmailService;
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
    private EmailService emailService;

    @Autowired
    public UsersController(UsersRepository usersRepository, UsersMapper userMapper, RoleRepository roleRepository,AuthenticationManager authenticationManager,JwtUtils jwtUtils, EmailService emailService) {
        this.usersRepository = usersRepository;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
        this.authenticationManager=authenticationManager;
        this.jwtUtils=jwtUtils;
        this.emailService=emailService;
    }

    //V
    @GetMapping("/getUser/{id}")
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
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
//עובד רק בלי שליחת מייל
//    @PostMapping("/signUp")
//    public ResponseEntity<Users> uploadUser(@RequestPart("image") MultipartFile file, @RequestPart("user") Users user) throws IOException {
//        try {
//            if (usersRepository.existsUsersByEmail(user.getEmail())) {
//                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//            }
//            //הצפנה
//            String pass = user.getPassword();
//            user.setPassword(new BCryptPasswordEncoder(8).encode(pass));
//
//            user.getRoles().add(roleRepository.findById((long) 1).get());
//            ImageUtils.uploadImage(file);
//            user.setImagePath(file.getOriginalFilename());
//            Users u = usersRepository.save(user);
//            return new ResponseEntity<>(u, HttpStatus.CREATED);
//        } catch (IOException e) {
//            System.out.println(e);
//            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }

    //V
    @PostMapping("/signUp")
    public ResponseEntity<Users> uploadUser(@RequestPart("image") MultipartFile file, @RequestPart("user") Users user) throws IOException {
        user.setPoints(10);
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

            // 1. שמירת המשתמש ב-DB (פעולה קיימת)
            Users u = usersRepository.save(user);

            // 2. --- 🚀 הוספת שליחת המייל האוטומטית ---
            try {
                // קורא לשירות המייל כדי לשלוח את האישור
                emailService.sendRegistrationConfirmation(
                        u.getEmail(), // כתובת המייל של המשתמש שנשמר
                        u.getUserName() // השם של המשתמש (בהנחה ש-Users מחזיק שדה כזה)
                );
            } catch (Exception mailException) {
                // חשוב: אם שליחת המייל נכשלת, לא לעצור את ההרשמה!
                System.err.println("Failed to send registration email to " + u.getEmail() + ": " + mailException.getMessage());
                // ההרשמה עדיין מוצלחת, רק המייל נכשל.
            }
            // ---------------------------------------------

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

//        @PostMapping("/signIn")
//        public ResponseEntity signIn(@RequestBody Users user) {
//          try {
//              Authentication authentication=authenticationManager
//                      .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(),user.getPassword()));
//
//              SecurityContextHolder.getContext().setAuthentication(authentication);
//              CustomUserDetails userDetails=(CustomUserDetails)authentication.getPrincipal();
//
//              ResponseCookie jwtCookie=jwtUtils.generateJwtCookie(userDetails);
//
//              return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,jwtCookie.toString())
//                      .body(userDetails.getUsername());
//
//          }
//          catch (Exception e) {
//            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//
//        }




    @PostMapping("/signIn")
    public ResponseEntity<?> signIn(@RequestBody Users user) { // שימוש ב-? מאפשר להחזיר גם טקסט וגם אובייקט
        Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();

        // בדיקה: האם המשתמש כבר מאומת (ולא אנונימי)?
        if (existingAuth != null && existingAuth.isAuthenticated() &&
                !(existingAuth instanceof AnonymousAuthenticationToken)) {

            return ResponseEntity.status(HttpStatus.CONFLICT) // זה יחזיר 409
                    .body("משתמש כבר מחובר למערכת. עליך להתנתק לפני התחברות מחדש.");
        }
        try {
            // שלב 1: בדיקה ידנית אם המייל קיים לפני ה-Authentication
            Users existingUser = usersRepository.getUsersByEmail(user.getEmail());
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("המייל " + user.getEmail() + " אינו רשום במערכת. כדאי להירשם!");
            }

            // שלב 2: ניסיון אימות סיסמה
            try {
                Authentication authentication = authenticationManager
                        .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);

                // שלב 3: החזרת המשתמש והעוגייה
                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                        .body(existingUser);

            } catch (BadCredentialsException e) {
                // אם הגענו לכאן, המייל קיים אבל הסיסמה לא נכונה
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("הסיסמה שהזנת אינה נכונה.");
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("שגיאת שרת פנימית: " + e.getMessage());
        }
    }
//
////כולל בדיקה האם כבר מחובר
//@PostMapping("/signIn")
////<?> האם בככונה לא היה פה:
//public ResponseEntity<Users> signIn(@Valid @RequestBody Users user) {
//    try {
//        Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();
//
//        if (existingAuth != null && existingAuth.isAuthenticated() &&
//                !(existingAuth.getPrincipal() instanceof String && existingAuth.getPrincipal().equals("anonymousUser"))) {
//
//            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
//        }
//        Authentication authentication = authenticationManager
//                .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
//        //שומר את האימות
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        //userDetails מכניס את הפרטים ל
//        //CustomUserDetails מסוג
//        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
//        //מכניס את הפרטים לעוגיה
//        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
//
//        // userDetails.getUsername() מחזיר את האימייל המאושר
//        String userEmail = userDetails.getUsername();
//
//        // שליפת המשתמש המלא לפי האימייל
//        Users authenticatedUser = usersRepository.getUsersByEmail(userEmail);
//
//        // בדיקה לשגיאה: אם המשתמש נמצא ב-DB
//        if (authenticatedUser == null) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        }
//
//        // שלב 4: החזרת התגובה המוצלחת (משתמש בגוף, JWT בכותרת)
//        return ResponseEntity.ok()
//                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
//                .body(authenticatedUser); // מחזיר את אובייקט Users השלם
//
//    } catch (Exception e) {
//        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//}

//    @PostMapping("/signOut")
//    public ResponseEntity signOut() {
//        try {
//            // 1. יצירת עוגייה שתבטל את ה-JWT Cookie הקיימת (הגדרת MaxAge ל-0)
//            // ההנחה היא שהמתודה generateNullJwtCookie קיימת ב-jwtUtils
//            ResponseCookie nullCookie = jwtUtils.generateNullJwtCookie();
//
//            // 2. ניקוי ה-Security Context (לא תמיד נחוץ, אך מומלץ)
//            SecurityContextHolder.clearContext();
//
//            // 3. החזרת תגובה עם העוגייה המבוטלת
//            return ResponseEntity.ok()
//                    .header(HttpHeaders.SET_COOKIE, nullCookie.toString())
//                    .body("You've been signed out successfully.");
//
//        } catch (Exception e) {
//            // טיפול בשגיאות (למרות שב-Logout זה נדיר)
//            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }

    @PostMapping("/signOut")
    public ResponseEntity<?> signOut() {
        try {
            ResponseCookie cookie = jwtUtils.getCleanJwtCookie();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body("you've been signed out!");

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



}


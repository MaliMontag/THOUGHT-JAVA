package org.example.demo.Controller;

import jakarta.validation.Valid;
import org.example.demo.Model.Thought;
import org.example.demo.Model.Users;
import org.example.demo.Service.*;
import org.example.demo.dto.ChatRequest;
import org.example.demo.dto.ThoughtDTO;
import org.example.demo.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/thoughts")
public class ThoughtController {
    private final CategoryRepository categoryRepository;
    private final UsersRepository usersRepository;
    ThoughtRepository thoughtRepository;
    ThoughtMapper thoughtMapper;
    private static String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "\\images\\";
    private AIChatService aiChatService;
    @Autowired
    public ThoughtController(ThoughtRepository thoughtRepository, ThoughtMapper thoughtMapper, AIChatService aiChatService, CategoryRepository categoryRepository, UsersRepository usersRepository) {
        this.thoughtRepository = thoughtRepository;
        this.thoughtMapper=thoughtMapper;
        this.aiChatService=aiChatService;
        //צריך את זה?
        this.categoryRepository = categoryRepository;
        this.usersRepository = usersRepository;
    }

    //V
    @GetMapping("/getThought/{id}")
    public ResponseEntity<ThoughtDTO> getThought(@PathVariable long id) throws IOException {
        Thought thought=thoughtRepository.findById(id).orElse(null);
        if(thought!=null)
            return new ResponseEntity<>(thoughtMapper.thoughtToDTO(thought), HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
//
    @GetMapping("/getThoughtsByUserId/{id}")
    public ResponseEntity<List<ThoughtDTO>> getThoughtsByUserId(@PathVariable long id) throws IOException {
       List<Thought> thoughts=thoughtRepository.getThoughtsByUser_Id(id);
        if(thoughts!=null)
            return new ResponseEntity<>(thoughtMapper.thoughtsToDTO(thoughts), HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    //V
    @GetMapping("/getAllThoughts")
    public ResponseEntity<List<ThoughtDTO>> getAllThoughts() {
        try {
            List<Thought> thoughts=thoughtRepository.findAll();
            return new ResponseEntity<>(thoughtMapper.thoughtsToDTO(thoughts), HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(null,HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PreAuthorize("hasRole('ADMIN') or isAuthenticated()")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteThought(@PathVariable long id) {
        try {
            Thought thought = thoughtRepository.findById(id).orElse(null);
            if (thought == null) {
                return new ResponseEntity<>("התוכן לא נמצא", HttpStatus.NOT_FOUND);
            }

            // שליפת הפרטים של המשתמש המחובר
            CustomUserDetails currentUser = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            boolean isAdmin = currentUser.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            // הבדיקה המכריעה: האם הוא אדמין או שהוא בעל ההגיג?
            if (isAdmin || thought.getUser().getId() == currentUser.getId()) {
                thoughtRepository.delete(thought);
                return new ResponseEntity<>("התוכן נמחק בהצלחה", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("אין לך הרשאה למחוק הגיג זה", HttpStatus.FORBIDDEN);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("שגיאה: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PreAuthorize("hasRole('ADMIN') or #thought.user.id == authentication.principal.id")
    @PostMapping("/uploadThought")
    public ResponseEntity<Thought> uploadThoughtWithPicture(@RequestPart("image") MultipartFile file,@Valid @RequestPart("thought") Thought thought) {
        try {
            ImageUtils.uploadImage(file);
            thought.setImagePath(file.getOriginalFilename());
            Thought t=thoughtRepository.save(thought);
            //הוספת נקודות
            long userId = thought.getUser().getId();
            Users userFromDb = usersRepository.findById(userId).orElse(null);
            if (userFromDb != null) {
                // 3. עדכון הניקוד על האובייקט האמיתי מה-DB
                userFromDb.setPoints(userFromDb.getPoints() + 20);

                // 4. שמירה - כאן Hibernate יודע לעדכן רק את השורה של המשתמש הזה
                usersRepository.save(userFromDb);
            }
            return new  ResponseEntity<>(t, HttpStatus.CREATED);
        } catch (IOException e) {
            System.out.println(e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/chat")
//
//    public String getResponse(@RequestParam String prompt){
//
//        return aiChatService.getResponse(prompt);
//    }

    @PostMapping("/chat")
//    public Flux<String> getResponse(@RequestBody ChatRequest chatRequest) {

    public String getResponse(@RequestBody ChatRequest chatRequest) {
        return aiChatService.getResponse2(chatRequest.message(), chatRequest.conversationId());
    }

//    @PostMapping("/search")
//    public String searchWithAI(@RequestBody String question) {
//        // כאן אנחנו מפעילים את הפונקציה שקוראת מה-DB
//        return aiChatService.getResponseFromDB(question);
//    }
}
    // --- צ'אט בהזרמה (Streaming - Agent) ---
//    @PostMapping(value = "/chat/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
//    @CrossOrigin(origins = "http://localhost:4200")
//    public Flux<String> streamChat(@RequestBody ChatRequest request) {
//        // תיקון: ב-Record משתמשים ב-message() וב-conversationId() בלי ה-get
//        return aiChatService.getResponseStream(request.message(), request.conversationId());
//    }



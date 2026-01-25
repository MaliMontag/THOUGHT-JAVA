package org.example.demo.Controller;

import jakarta.validation.Valid;
import org.example.demo.Model.Response;
import org.example.demo.Model.Thought;
import org.example.demo.Model.Users;
import org.example.demo.Service.ResponseRepository;
import org.example.demo.Service.ThoughtRepository;
import org.example.demo.Service.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responses")
public class ResponseController {
    private final UsersRepository usersRepository;
    ResponseRepository responseRepository;
    ThoughtRepository thoughtRepository;
    @Autowired
    public ResponseController(ThoughtRepository thoughtRepository,ResponseRepository responseRepository, UsersRepository usersRepository) {
        this.responseRepository = responseRepository;
        this.usersRepository = usersRepository;
        this.thoughtRepository=thoughtRepository;
    }

    //V
    @GetMapping("/getResponse/{id}")
    public ResponseEntity<Response> get(@PathVariable long id) {
        Response response = responseRepository.findById(id).orElse(null);
        if (response != null)
            return new ResponseEntity<>(response, HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
//V
    @GetMapping("/getResponses")
    public ResponseEntity<List<Response>> getAllResponses(){
        try{
            List<Response> responses=responseRepository.findAll();
            return new ResponseEntity<>(responses, HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
//V
//    @PostMapping("/addResponse")
//    public ResponseEntity<Response> post(@Valid @RequestBody Response response) {
//        try {
//            Response newResponse = responseRepository.save(response);
//            long userCreatorID=response.getThought().getUser().getId();
//            Users userCreator=usersRepository.findById(userCreatorID).orElse(null);
//            if(userCreator!=null){
//                userCreator.setPoints(userCreator.getPoints()+5);
//            }
//            return new ResponseEntity<>(newResponse, HttpStatus.CREATED);
//        } catch (Exception e) {
//            System.out.println(e);
//            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
// בתוך ה-post method של ה-ResponseController:

    @PostMapping("/addResponse")
    public ResponseEntity<Response> post(@Valid @RequestBody Response response) {
        try {
            // 1. קודם כל שומרים את התגובה (כמו שעשית)
            Response newResponse = responseRepository.save(response);

            // 2. עכשיו, במקום לסמוך על מה שבא מה-Angular, נשלוף את ההגיג מה-DB
            Long thoughtId = response.getThought().getId();

            // כאן אנחנו משתמשים ב-ThoughtRepository כדי להביא את כל המידע
            Thought fullThought = thoughtRepository.findById(thoughtId).orElse(null);

            if (fullThought != null && fullThought.getUser() != null) {
                // 3. עכשיו יש לנו את המשתמש באמת! אפשר לעדכן לו נקודות
                Users userCreator = fullThought.getUser();
                userCreator.setPoints(userCreator.getPoints() + 5);

                // 4. חשוב מאוד: לשמור את המשתמש המעודכן
                usersRepository.save(userCreator);
            }

            return new ResponseEntity<>(newResponse, HttpStatus.CREATED);

        } catch (Exception e) {
            e.printStackTrace(); // זה ידפיס לך בטרמינל את השגיאה אם תהיה
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

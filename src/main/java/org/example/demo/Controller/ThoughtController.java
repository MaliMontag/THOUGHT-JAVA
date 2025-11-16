package org.example.demo.Controller;

import org.example.demo.Model.Thought;
import org.example.demo.Service.ImageUtils;
import org.example.demo.Service.ThoughtMapper;
import org.example.demo.Service.ThoughtRepository;
import org.example.demo.dto.ThoughtDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/thoughts")
public class ThoughtController {
    ThoughtRepository thoughtRepository;
    ThoughtMapper thoughtMapper;
    private static String UPLOAD_DIRECTORY = System.getProperty("user.dir") + "\\images\\";

    @Autowired
    public ThoughtController(ThoughtRepository thoughtRepository, ThoughtMapper thoughtMapper) {
        this.thoughtRepository = thoughtRepository;
        this.thoughtMapper=thoughtMapper;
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
//V
    @PostMapping("/uploadThought")
    public ResponseEntity<Thought> uploadThoughtWithPicture(@RequestPart("image") MultipartFile file, Thought thought) {
        try {
            ImageUtils.uploadImage(file);
            thought.setImagePath(file.getOriginalFilename());
            Thought t=thoughtRepository.save(thought);
            return new  ResponseEntity<>(t, HttpStatus.CREATED);
        } catch (IOException e) {
            System.out.println(e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

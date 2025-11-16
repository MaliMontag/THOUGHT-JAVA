package org.example.demo.Controller;

import org.example.demo.Model.Likes;
import org.example.demo.Service.LikesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/likes")
public class LikesController {
    LikesRepository likesRepository;

    @Autowired
    public LikesController(LikesRepository likesRepository) {
        this.likesRepository = likesRepository;
    }
//V
    @GetMapping("/getLike/{id}")
    public ResponseEntity<Likes> get(@PathVariable long id) {
        Likes  likes = likesRepository.findById(id).get();
        if ( likes != null)
            return new ResponseEntity<>( likes, HttpStatus.OK);
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
//V
    @GetMapping("/getLikes")
    public ResponseEntity<List<Likes>> getAllLikes(){
        try{
            List<Likes> likes=likesRepository.findAll();
            return new ResponseEntity<>(likes, HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
//V
    @PostMapping("/addLikes")
    public ResponseEntity<Likes> post(@RequestBody Likes  likes) {
        try {
            Likes  like = likesRepository.save( likes);
            return new ResponseEntity<>( like, HttpStatus.CREATED);
        } catch (Exception e) {
            System.out.println(e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

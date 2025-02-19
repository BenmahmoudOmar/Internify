package com.esprit.spring.PiProject.Controllers;

import com.esprit.spring.PiProject.Services.ICommentService;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Comment;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/Comment")
public class CommentController {
    ICommentService commentService;

    @GetMapping("/retrieve-all-comments")
    public List<Comment> getComments() {
        List<Comment> listComments = commentService.GetAllComments();
        return listComments;
    }

    @PostMapping("/Add-Comment")
    public Comment addComment(@RequestBody Comment comment) {
        return commentService.AddCommment(comment);
    }

    @DeleteMapping("/Delete-Comment/{id}")
    public void deleteComment(@PathVariable Long id) {
        commentService.DeleteComment(id);
    }

    @PutMapping("/Update-Comment")
    public Comment updateComment(@RequestBody Comment comment) {
        return commentService.EditComment(comment);
    }
    @PutMapping("/Add-Comment-Offer/{offerId}/{userId}")
     public Comment addCommentOffer(@PathVariable Long offerId, @PathVariable int userId, @RequestParam String content) {
        return commentService.addCommentToOffer(offerId,userId,content);
    }
}

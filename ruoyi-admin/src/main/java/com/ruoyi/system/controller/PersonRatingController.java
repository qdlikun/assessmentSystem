package com.ruoyi.system.controller;

import com.ruoyi.system.domain.PersonRating;
import com.ruoyi.system.service.PersonRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/person/rating")
public class PersonRatingController {

    @Autowired
    private PersonRatingService personRatingService;

    @GetMapping("/{personId}")
    public ResponseEntity<PersonRating> getPersonRating(@PathVariable Long personId) {
        PersonRating rating = personRatingService.getPersonRating(personId);
        return ResponseEntity.ok(rating);
    }
}

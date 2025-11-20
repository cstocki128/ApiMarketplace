package com.hackerrank.sample.controller;

import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.service.ItemService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

//@RestController
public class ItemController {
//    @Autowired
//    private ItemService itemService;
//
//    @GetMapping("/")
//    @ResponseBody
//    public String home() {
//        return "Default Java 21 Project Home Page";
//    }
//
//    @RequestMapping(value = "/model", method = RequestMethod.POST, consumes = "application/json")
//    @ResponseStatus(HttpStatus.CREATED)
//    public void createNewModel(@RequestBody @Valid Item item) {
//        /* write your code here */
//    }
//
//    @RequestMapping(value = "/erase", method = RequestMethod.DELETE)
//    @ResponseStatus(HttpStatus.OK)
//    public void deleteAllModels() {
//        /* write your code here */
//    }
//
//    @RequestMapping(value = "/model/{id}", method = RequestMethod.DELETE)
//    @ResponseStatus(HttpStatus.OK)
//    public void deleteModelById(@RequestParam Long id) {
//        /* write your code here */
//    }
//
//    @RequestMapping(value = "/model", method = RequestMethod.GET)
//    @ResponseStatus(HttpStatus.OK)
//    public List<Item> getAllModels() {
//        /* write your code here */
//        return List.of();
//    }
//
//    @RequestMapping(value = "/model/{id}", method = RequestMethod.GET)
//    @ResponseStatus(HttpStatus.OK)
//    public Item getModelById(Long id) {
//        /* write your code here */
//        return null;
//    }
}

package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//@Service("modelService")
public class ItemServiceImpl /*implements ItemService*/ {
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Override
//    public void deleteAllModels() {
//        itemRepository.deleteAllInBatch();
//    }
//
//    @Override
//    public void deleteModelById(Long id) {
//        itemRepository.deleteById(id);
//    }
//
//    @Override
//    public void createModel(Item item) {
//        Optional<Item> existingModel = itemRepository.findById(item.getId());
//
//        if (existingModel.isPresent()) {
//            throw new BadResourceRequestException("Model with same id exists.");
//        }
//
//        itemRepository.save(item);
//    }
//
//    @Override
//    public Item getModelById(Long id) {
//        Optional<Item> model = itemRepository.findById(id);
//
//        if (model.isEmpty()) {
//            throw new NoSuchResourceFoundException("No model with given id found.");
//        }
//
//        return model.get();
//    }
//
//    @Override
//    public List<Item> getAllModels() {
//        return itemRepository.findAll();
//    }
}
